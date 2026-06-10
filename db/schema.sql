CREATE DATABASE IF NOT EXISTS bank_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE bank_system;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS transaction_record;
DROP TABLE IF EXISTS loan_audit_log;
DROP TABLE IF EXISTS credit_assessment;
DROP TABLE IF EXISTS loan;
DROP TABLE IF EXISTS account;
DROP TABLE IF EXISTS `user`;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE `user` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN' COMMENT '角色：ADMIN管理员，USER普通用户',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

CREATE TABLE account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '账户ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    account_no VARCHAR(32) NOT NULL UNIQUE COMMENT '银行账号',
    account_name VARCHAR(50) NOT NULL COMMENT '账户姓名',
    id_card VARCHAR(32) NOT NULL COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '预留手机号',
    account_type VARCHAR(20) NOT NULL DEFAULT 'SAVINGS' COMMENT '账户类型：SAVINGS储蓄，CREDIT信用',
    balance DECIMAL(18, 2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常，0冻结，2注销',
    open_date DATE NOT NULL COMMENT '开户日期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_account_user FOREIGN KEY (user_id) REFERENCES `user` (id),
    INDEX idx_account_user_id (user_id),
    INDEX idx_account_no (account_no),
    INDEX idx_account_name (account_name)
) COMMENT '银行账户表';

CREATE TABLE loan (
    loan_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '贷款ID',
    account_id BIGINT NOT NULL COMMENT '账户ID',
    loan_amount DECIMAL(18, 2) NOT NULL COMMENT '贷款金额',
    interest_rate DECIMAL(8, 4) NOT NULL DEFAULT 0.0000 COMMENT '年利率',
    loan_date DATE NOT NULL COMMENT '贷款日期',
    repay_status TINYINT NOT NULL DEFAULT 0 COMMENT '还款状态：0未还款，1已还款',
    audit_status VARCHAR(30) NOT NULL DEFAULT 'APPROVED' COMMENT '审批状态：PENDING_REVIEW待审核，APPROVED通过，REJECTED拒绝',
    audit_reason VARCHAR(255) COMMENT '审批原因',
    audit_time DATETIME COMMENT '审批时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_loan_account FOREIGN KEY (account_id) REFERENCES account (id),
    INDEX idx_loan_account_id (account_id),
    INDEX idx_loan_repay_status (repay_status),
    INDEX idx_loan_audit_status (audit_status),
    INDEX idx_loan_account_audit (account_id, audit_status)
) COMMENT '贷款表';

CREATE TABLE credit_assessment (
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

CREATE TABLE loan_audit_log (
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

CREATE TABLE transaction_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '交易流水ID',
    account_id BIGINT NOT NULL COMMENT '账户ID',
    loan_id BIGINT NULL COMMENT '关联贷款ID，还款或贷款交易可使用',
    transaction_no VARCHAR(40) NOT NULL UNIQUE COMMENT '交易流水号',
    transaction_type VARCHAR(20) NOT NULL COMMENT '交易类型：DEPOSIT存款，WITHDRAW取款，LOAN贷款，REPAYMENT还款',
    amount DECIMAL(18, 2) NOT NULL COMMENT '交易金额',
    before_balance DECIMAL(18, 2) NOT NULL COMMENT '交易前余额',
    balance_after DECIMAL(18, 2) NOT NULL COMMENT '交易后余额',
    remark VARCHAR(255) COMMENT '备注',
    transaction_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_transaction_account FOREIGN KEY (account_id) REFERENCES account (id),
    CONSTRAINT fk_transaction_loan FOREIGN KEY (loan_id) REFERENCES loan (loan_id),
    INDEX idx_transaction_account_id (account_id),
    INDEX idx_transaction_loan_id (loan_id),
    INDEX idx_transaction_no (transaction_no),
    INDEX idx_transaction_account_time (account_id, create_time),
    INDEX idx_transaction_time (transaction_time),
    INDEX idx_transaction_create_time (create_time),
    INDEX idx_transaction_type (transaction_type)
) COMMENT '交易流水表';

CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '操作日志ID',
    user_id BIGINT NULL COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    module VARCHAR(50) NOT NULL COMMENT '操作模块',
    operation VARCHAR(100) NOT NULL COMMENT '操作内容',
    request_method VARCHAR(10) COMMENT '请求方式',
    request_uri VARCHAR(255) COMMENT '请求地址',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    cost_time BIGINT COMMENT '耗时毫秒',
    result VARCHAR(20) COMMENT '操作结果：SUCCESS成功，FAIL失败',
    error_message VARCHAR(500) COMMENT '异常信息',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    CONSTRAINT fk_operation_log_user FOREIGN KEY (user_id) REFERENCES `user` (id),
    INDEX idx_operation_log_user_id (user_id),
    INDEX idx_operation_log_module (module),
    INDEX idx_operation_log_create_time (create_time)
) COMMENT '操作日志表';

INSERT INTO `user` (username, password, real_name, phone, role, status)
VALUES ('user', '123456', '系统管理员', '13800000000', 'ADMIN', 1);

INSERT INTO account (user_id, account_no, account_name, id_card, phone, account_type, balance, status, open_date)
VALUES
(1, '100000000001', '张三', '420100199901010011', '13800000001', 'SAVINGS', 5000.00, 1, CURRENT_DATE),
(1, '100000000002', '李四', '420100199902020022', '13800000002', 'SAVINGS', 8000.00, 1, CURRENT_DATE);
