USE bank_system;

DROP PROCEDURE IF EXISTS add_column_if_missing;

DROP PROCEDURE IF EXISTS add_index_if_missing;
DELIMITER //
CREATE PROCEDURE add_index_if_missing(
    IN table_name_param VARCHAR(64),
    IN index_name_param VARCHAR(64),
    IN ddl_param TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = table_name_param
          AND INDEX_NAME = index_name_param
    ) THEN
        SET @ddl_sql = ddl_param;
        PREPARE stmt FROM @ddl_sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END //
DELIMITER ;

CALL add_index_if_missing('loan', 'idx_loan_audit_status',
    'CREATE INDEX idx_loan_audit_status ON loan (audit_status)');
CALL add_index_if_missing('loan', 'idx_loan_account_audit',
    'CREATE INDEX idx_loan_account_audit ON loan (account_id, audit_status)');

DROP PROCEDURE IF EXISTS add_index_if_missing;
DELIMITER //
CREATE PROCEDURE add_column_if_missing(
    IN table_name_param VARCHAR(64),
    IN column_name_param VARCHAR(64),
    IN ddl_param TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = table_name_param
          AND COLUMN_NAME = column_name_param
    ) THEN
        SET @ddl_sql = ddl_param;
        PREPARE stmt FROM @ddl_sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END //
DELIMITER ;

CALL add_column_if_missing('loan', 'audit_status',
    'ALTER TABLE loan ADD COLUMN audit_status VARCHAR(30) NOT NULL DEFAULT ''APPROVED'' COMMENT ''审批状态：PENDING_REVIEW待审核，APPROVED通过，REJECTED拒绝'' AFTER repay_status');
CALL add_column_if_missing('loan', 'audit_reason',
    'ALTER TABLE loan ADD COLUMN audit_reason VARCHAR(255) COMMENT ''审批原因'' AFTER audit_status');
CALL add_column_if_missing('loan', 'audit_time',
    'ALTER TABLE loan ADD COLUMN audit_time DATETIME COMMENT ''审批时间'' AFTER audit_reason');

DROP PROCEDURE IF EXISTS add_column_if_missing;

CREATE TABLE IF NOT EXISTS credit_assessment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '征信评估ID',
    account_id BIGINT NOT NULL COMMENT '账户ID',
    credit_score INT NOT NULL COMMENT '信用分',
    monthly_income DECIMAL(18, 2) NOT NULL COMMENT '月收入',
    existing_debt DECIMAL(18, 2) NOT NULL DEFAULT 0.00 COMMENT '已有贷款总额',
    overdue_count INT NOT NULL DEFAULT 0 COMMENT '逾期次数',
    age INT NOT NULL COMMENT '年龄',
    work_years INT NOT NULL DEFAULT 0 COMMENT '工作年限',
    historical_loan_count INT NOT NULL DEFAULT 0 COMMENT '历史贷款次数',
    credit_level CHAR(1) NOT NULL COMMENT '信用等级：A优秀，B良好，C一般，D风险',
    assessment_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评估时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_credit_assessment_account FOREIGN KEY (account_id) REFERENCES account (id),
    INDEX idx_credit_account_id (account_id),
    INDEX idx_credit_level (credit_level),
    INDEX idx_credit_assessment_time (assessment_time),
    INDEX idx_credit_account_time (account_id, assessment_time)
) COMMENT '征信评估表';

CREATE TABLE IF NOT EXISTS loan_audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '贷款审批日志ID',
    loan_id BIGINT NOT NULL COMMENT '贷款ID',
    audit_result VARCHAR(30) NOT NULL COMMENT '审核结果：PENDING_REVIEW待审核，APPROVED通过，REJECTED拒绝',
    audit_reason VARCHAR(255) COMMENT '审核原因',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请/审核时间',
    CONSTRAINT fk_loan_audit_log_loan FOREIGN KEY (loan_id) REFERENCES loan (loan_id),
    INDEX idx_audit_log_loan_id (loan_id),
    INDEX idx_audit_log_result (audit_result),
    INDEX idx_audit_log_create_time (create_time)
) COMMENT '贷款审批日志表';

UPDATE loan
SET audit_status = COALESCE(audit_status, 'APPROVED'),
    audit_reason = COALESCE(audit_reason, '历史贷款数据默认通过'),
    audit_time = COALESCE(audit_time, CONCAT(loan_date, ' 00:00:00'))
WHERE audit_status IS NULL
   OR audit_reason IS NULL
   OR audit_time IS NULL;
