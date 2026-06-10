USE bank_system;

SET @admin_id := (SELECT id FROM `user` WHERE username = 'user' LIMIT 1);

INSERT INTO account (user_id, account_no, account_name, id_card, phone, account_type, balance, status, open_date)
VALUES
(@admin_id, '100000000003', '王五', '420100199903030033', '13800000003', 'SAVINGS', 23800.00, 1, '2025-07-16'),
(@admin_id, '100000000004', '赵六', '420100199904040044', '13800000004', 'SAVINGS', 152300.50, 1, '2025-08-08'),
(@admin_id, '100000000005', '孙七', '420100199905050055', '13800000005', 'SAVINGS', 7850.00, 1, '2025-09-21'),
(@admin_id, '100000000006', '周八', '420100199906060066', '13800000006', 'CREDIT', 35000.00, 1, '2025-10-11'),
(@admin_id, '100000000007', '吴九', '420100199907070077', '13800000007', 'SAVINGS', 420000.00, 1, '2025-11-03'),
(@admin_id, '100000000008', '郑十', '420100199908080088', '13800000008', 'SAVINGS', 9650.00, 1, '2025-12-19'),
(@admin_id, '100000000009', '冯一', '420100199909090099', '13800000009', 'SAVINGS', 60120.75, 1, '2026-01-06'),
(@admin_id, '100000000010', '陈二', '420100199910100010', '13800000010', 'SAVINGS', 1200.00, 1, '2026-02-14'),
(@admin_id, '100000000011', '刘芳', '420100199911110011', '13800000011', 'SAVINGS', 88700.00, 1, '2026-03-02'),
(@admin_id, '100000000012', '黄强', '420100199912120012', '13800000012', 'CREDIT', 214500.25, 1, '2026-04-18')
ON DUPLICATE KEY UPDATE
account_name = VALUES(account_name),
phone = VALUES(phone),
account_type = VALUES(account_type),
balance = VALUES(balance),
status = VALUES(status),
open_date = VALUES(open_date);

INSERT INTO loan (account_id, loan_amount, interest_rate, loan_date, repay_status)
SELECT id, 50000.00, 0.0450, '2026-01-12', 0 FROM account
WHERE account_no = '100000000004'
  AND NOT EXISTS (SELECT 1 FROM loan l WHERE l.account_id = account.id AND l.loan_amount = 50000.00 AND l.loan_date = '2026-01-12');

INSERT INTO loan (account_id, loan_amount, interest_rate, loan_date, repay_status)
SELECT id, 120000.00, 0.0520, '2026-02-20', 0 FROM account
WHERE account_no = '100000000007'
  AND NOT EXISTS (SELECT 1 FROM loan l WHERE l.account_id = account.id AND l.loan_amount = 120000.00 AND l.loan_date = '2026-02-20');

INSERT INTO loan (account_id, loan_amount, interest_rate, loan_date, repay_status)
SELECT id, 30000.00, 0.0380, '2026-03-08', 1 FROM account
WHERE account_no = '100000000011'
  AND NOT EXISTS (SELECT 1 FROM loan l WHERE l.account_id = account.id AND l.loan_amount = 30000.00 AND l.loan_date = '2026-03-08');

UPDATE loan
SET audit_status = COALESCE(audit_status, 'APPROVED'),
    audit_reason = COALESCE(audit_reason, '历史贷款数据默认通过'),
    audit_time = COALESCE(audit_time, CONCAT(loan_date, ' 00:00:00'))
WHERE audit_status IS NULL
   OR audit_reason IS NULL
   OR audit_time IS NULL;

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 92, 28000.00, 0.00, 0, 35, 12, 2, 'A', '2026-06-01 09:00:00'
FROM account WHERE account_no = '100000000003'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 86, 18000.00, 50000.00, 0, 39, 15, 3, 'B', '2026-06-01 09:10:00'
FROM account WHERE account_no = '100000000004'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 68, 7600.00, 0.00, 1, 29, 5, 0, 'C', '2026-06-01 09:20:00'
FROM account WHERE account_no = '100000000005'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 58, 5200.00, 0.00, 4, 24, 2, 0, 'D', '2026-06-01 09:30:00'
FROM account WHERE account_no = '100000000006'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 96, 52000.00, 120000.00, 0, 42, 18, 4, 'A', '2026-06-01 09:40:00'
FROM account WHERE account_no = '100000000007'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 73, 9200.00, 0.00, 1, 31, 7, 1, 'C', '2026-06-01 09:50:00'
FROM account WHERE account_no = '100000000008'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 82, 16800.00, 0.00, 0, 33, 9, 1, 'B', '2026-06-01 10:00:00'
FROM account WHERE account_no = '100000000009'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 55, 4300.00, 0.00, 2, 22, 1, 0, 'D', '2026-06-01 10:10:00'
FROM account WHERE account_no = '100000000010'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 79, 13600.00, 0.00, 0, 36, 10, 2, 'B', '2026-06-01 10:20:00'
FROM account WHERE account_no = '100000000011'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO credit_assessment
(account_id, credit_score, monthly_income, existing_debt, overdue_count, age, work_years, historical_loan_count, credit_level, assessment_time)
SELECT id, 91, 31000.00, 0.00, 0, 45, 20, 1, 'A', '2026-06-01 10:30:00'
FROM account WHERE account_no = '100000000012'
  AND NOT EXISTS (SELECT 1 FROM credit_assessment ca WHERE ca.account_id = account.id);

INSERT INTO loan_audit_log (loan_id, audit_result, audit_reason, create_time)
SELECT loan_id, 'APPROVED', '历史贷款数据默认通过', CONCAT(loan_date, ' 09:00:00')
FROM loan l
WHERE NOT EXISTS (SELECT 1 FROM loan_audit_log log WHERE log.loan_id = l.loan_id);

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202507160001', 'DEPOSIT', 20000.00, 0.00, 20000.00, '开户现金存入', '2025-07-16 09:18:22', '2025-07-16 09:18:22'
FROM account WHERE account_no = '100000000003';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202507200002', 'DEPOSIT', 5000.00, 20000.00, 25000.00, '工资代发', '2025-07-20 10:26:11', '2025-07-20 10:26:11'
FROM account WHERE account_no = '100000000003';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202507260003', 'WITHDRAW', 1200.00, 25000.00, 23800.00, 'ATM取款', '2025-07-26 18:35:02', '2025-07-26 18:35:02'
FROM account WHERE account_no = '100000000003';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202508080001', 'DEPOSIT', 100000.00, 0.00, 100000.00, '大额定期转入', '2025-08-08 11:03:44', '2025-08-08 11:03:44'
FROM account WHERE account_no = '100000000004';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT a.id, l.loan_id, 'TX202601120001', 'LOAN', 50000.00, 102300.50, 152300.50, '个人经营贷款放款', '2026-01-12 15:42:28', '2026-01-12 15:42:28'
FROM account a JOIN loan l ON l.account_id = a.id AND l.loan_amount = 50000.00 AND l.loan_date = '2026-01-12'
WHERE a.account_no = '100000000004';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202509210001', 'DEPOSIT', 10000.00, 0.00, 10000.00, '移动银行存入', '2025-09-21 14:11:09', '2025-09-21 14:11:09'
FROM account WHERE account_no = '100000000005';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202510020001', 'WITHDRAW', 2150.00, 10000.00, 7850.00, '生活消费取款', '2025-10-02 19:28:41', '2025-10-02 19:28:41'
FROM account WHERE account_no = '100000000005';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202510110001', 'DEPOSIT', 35000.00, 0.00, 35000.00, '信用账户初始额度', '2025-10-11 09:50:00', '2025-10-11 09:50:00'
FROM account WHERE account_no = '100000000006';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202511030001', 'DEPOSIT', 300000.00, 0.00, 300000.00, '企业分红转入', '2025-11-03 10:02:19', '2025-11-03 10:02:19'
FROM account WHERE account_no = '100000000007';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT a.id, l.loan_id, 'TX202602200001', 'LOAN', 120000.00, 300000.00, 420000.00, '住房装修贷款放款', '2026-02-20 16:30:36', '2026-02-20 16:30:36'
FROM account a JOIN loan l ON l.account_id = a.id AND l.loan_amount = 120000.00 AND l.loan_date = '2026-02-20'
WHERE a.account_no = '100000000007';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202512190001', 'DEPOSIT', 12000.00, 0.00, 12000.00, '柜面现金存款', '2025-12-19 13:21:57', '2025-12-19 13:21:57'
FROM account WHERE account_no = '100000000008';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202512280001', 'WITHDRAW', 2350.00, 12000.00, 9650.00, '节假日消费取款', '2025-12-28 17:46:31', '2025-12-28 17:46:31'
FROM account WHERE account_no = '100000000008';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202601060001', 'DEPOSIT', 60120.75, 0.00, 60120.75, '理财赎回入账', '2026-01-06 12:05:18', '2026-01-06 12:05:18'
FROM account WHERE account_no = '100000000009';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202602140001', 'DEPOSIT', 5000.00, 0.00, 5000.00, '开户首存', '2026-02-14 08:58:49', '2026-02-14 08:58:49'
FROM account WHERE account_no = '100000000010';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202602150001', 'WITHDRAW', 3800.00, 5000.00, 1200.00, '跨行取款', '2026-02-15 20:10:04', '2026-02-15 20:10:04'
FROM account WHERE account_no = '100000000010';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202603020001', 'DEPOSIT', 60000.00, 0.00, 60000.00, '奖金转入', '2026-03-02 09:31:26', '2026-03-02 09:31:26'
FROM account WHERE account_no = '100000000011';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT a.id, l.loan_id, 'TX202603080001', 'LOAN', 30000.00, 60000.00, 90000.00, '短期周转贷款放款', '2026-03-08 10:44:13', '2026-03-08 10:44:13'
FROM account a JOIN loan l ON l.account_id = a.id AND l.loan_amount = 30000.00 AND l.loan_date = '2026-03-08'
WHERE a.account_no = '100000000011';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT a.id, l.loan_id, 'TX202604010001', 'REPAYMENT', 31300.00, 90000.00, 58700.00, '短期贷款结清还款', '2026-04-01 14:19:52', '2026-04-01 14:19:52'
FROM account a JOIN loan l ON l.account_id = a.id AND l.loan_amount = 30000.00 AND l.loan_date = '2026-03-08'
WHERE a.account_no = '100000000011';

INSERT IGNORE INTO transaction_record
(account_id, loan_id, transaction_no, transaction_type, amount, before_balance, balance_after, remark, transaction_time, create_time)
SELECT id, NULL, 'TX202604180001', 'DEPOSIT', 214500.25, 0.00, 214500.25, '资产配置入账', '2026-04-18 11:52:22', '2026-04-18 11:52:22'
FROM account WHERE account_no = '100000000012';

INSERT INTO operation_log
(user_id, username, module, operation, request_method, request_uri, ip_address, cost_time, result, error_message, create_time)
VALUES
(@admin_id, 'user', '用户登录', '登录', 'POST', '/login', '127.0.0.1', 38, 'SUCCESS', NULL, '2026-06-09 09:05:11'),
(@admin_id, 'user', '账户管理', '开户', 'POST', '/accounts', '127.0.0.1', 52, 'SUCCESS', NULL, '2026-06-09 09:12:42'),
(@admin_id, 'user', '账户交易', '存款', 'POST', '/transactions/deposit', '127.0.0.1', 67, 'SUCCESS', NULL, '2026-06-09 09:15:01'),
(@admin_id, 'user', '账户交易', '取款', 'POST', '/transactions/withdraw', '127.0.0.1', 61, 'SUCCESS', NULL, '2026-06-09 09:17:28'),
(@admin_id, 'user', '贷款管理', '贷款', 'POST', '/loans', '127.0.0.1', 88, 'SUCCESS', NULL, '2026-06-09 09:21:35'),
(@admin_id, 'user', '贷款管理', '还款', 'POST', '/loans/3/repay', '127.0.0.1', 94, 'SUCCESS', NULL, '2026-06-09 09:25:16'),
(@admin_id, 'user', '交易流水', '导出Excel', 'GET', '/transaction/export', '127.0.0.1', 122, 'SUCCESS', NULL, '2026-06-09 09:30:48');
