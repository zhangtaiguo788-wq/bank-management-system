package com.bank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bank.entity.Account;
import com.bank.entity.CreditAssessment;
import com.bank.entity.Loan;
import com.bank.entity.TransactionRecord;
import com.bank.mapper.AccountMapper;
import com.bank.mapper.LoanMapper;
import com.bank.mapper.TransactionRecordMapper;
import com.bank.service.CreditAssessmentService;
import com.bank.service.LoanAuditLogService;
import com.bank.service.LoanService;
import com.bank.vo.CreditAssessmentRequest;
import com.bank.vo.LoanApplicationResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl extends ServiceImpl<LoanMapper, Loan> implements LoanService {

    private static final int UNPAID = 0;
    private static final int PAID = 1;
    private static final BigDecimal MAX_DEBT_RATIO = new BigDecimal("0.70");
    private static final String LOAN = "LOAN";
    private static final String REPAYMENT = "REPAYMENT";
    private static final String PENDING_REVIEW = "PENDING_REVIEW";
    private static final String APPROVED = "APPROVED";
    private static final String REJECTED = "REJECTED";

    private final AccountMapper accountMapper;
    private final TransactionRecordMapper transactionRecordMapper;
    private final CreditAssessmentService creditAssessmentService;
    private final LoanAuditLogService loanAuditLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoanApplicationResultVO applyLoan(Long accountId,
                                             BigDecimal loanAmount,
                                             BigDecimal interestRate,
                                             CreditAssessmentRequest assessmentRequest) {
        Account account = getNormalAccount(accountId);
        validateAmount(loanAmount);
        validateInterestRate(interestRate);

        CreditAssessmentRequest request = assessmentRequest == null ? new CreditAssessmentRequest() : assessmentRequest;
        request.setAccountId(accountId);
        CreditAssessment assessment = creditAssessmentService.generateAssessment(request);

        BigDecimal maxLoanAmount = creditAssessmentService.getMaxLoanAmount(assessment.getCreditLevel());
        BigDecimal debtRatio = creditAssessmentService.calculateDebtRatio(
                assessment.getExistingDebt(),
                assessment.getMonthlyIncome()
        );
        AuditDecision decision = decideAuditResult(assessment, loanAmount, maxLoanAmount, debtRatio);

        Loan loan = new Loan();
        loan.setAccountId(accountId);
        loan.setLoanAmount(loanAmount);
        loan.setInterestRate(interestRate);
        loan.setLoanDate(LocalDate.now());
        loan.setRepayStatus(UNPAID);
        loan.setAuditStatus(decision.auditStatus());
        loan.setAuditReason(decision.auditReason());
        loan.setAuditTime(LocalDateTime.now());
        save(loan);

        if (APPROVED.equals(decision.auditStatus())) {
            disburseLoan(account, loan, "贷款审批通过自动放款");
        }
        loanAuditLogService.record(loan.getLoanId(), decision.auditStatus(), decision.auditReason());

        LoanApplicationResultVO result = new LoanApplicationResultVO();
        result.setLoan(loan);
        result.setCreditAssessment(assessment);
        result.setMaxLoanAmount(maxLoanAmount);
        result.setDebtRatio(debtRatio);
        result.setAuditResult(decision.auditStatus());
        result.setAuditReason(decision.auditReason());
        return result;
    }

    @Override
    public List<Loan> listLoans(Long accountId, Integer repayStatus, String auditStatus) {
        LambdaQueryWrapper<Loan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(accountId != null, Loan::getAccountId, accountId)
                .eq(repayStatus != null, Loan::getRepayStatus, repayStatus)
                .eq(auditStatus != null && !auditStatus.isBlank(), Loan::getAuditStatus, auditStatus)
                .orderByDesc(Loan::getLoanDate)
                .orderByDesc(Loan::getLoanId);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Loan repayLoan(Long loanId) {
        Loan loan = getById(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("贷款记录不存在");
        }
        if (!APPROVED.equals(resolveAuditStatus(loan))) {
            throw new IllegalArgumentException("贷款尚未审批通过，不能还款");
        }
        if (loan.getRepayStatus() != null && loan.getRepayStatus() == PAID) {
            throw new IllegalArgumentException("该贷款已还清");
        }

        Account account = getNormalAccount(loan.getAccountId());
        BigDecimal repayAmount = calculateRepayAmount(loan);
        if (account.getBalance().compareTo(repayAmount) < 0) {
            throw new IllegalArgumentException("账户余额不足，应还金额：" + repayAmount + "，当前余额：" + account.getBalance());
        }

        BigDecimal beforeBalance = account.getBalance();
        BigDecimal balanceAfter = beforeBalance.subtract(repayAmount);
        account.setBalance(balanceAfter);
        accountMapper.updateById(account);

        loan.setRepayStatus(PAID);
        updateById(loan);

        createTransactionRecord(account.getId(), loan.getLoanId(), REPAYMENT, repayAmount, beforeBalance, balanceAfter, "贷款还款");
        return loan;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Loan updateRepayStatus(Long loanId, Integer repayStatus) {
        if (repayStatus == null || (repayStatus != UNPAID && repayStatus != PAID)) {
            throw new IllegalArgumentException("还款状态只能是0未还款或1已还款");
        }
        Loan loan = getById(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("贷款记录不存在");
        }
        loan.setRepayStatus(repayStatus);
        updateById(loan);
        return loan;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Loan updateAuditStatus(Long loanId, String auditStatus, String auditReason) {
        Loan loan = getById(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("贷款记录不存在");
        }
        validateAuditStatus(auditStatus);
        String oldStatus = resolveAuditStatus(loan);
        loan.setAuditStatus(auditStatus);
        loan.setAuditReason(auditReason == null || auditReason.isBlank() ? "人工更新审批状态" : auditReason);
        loan.setAuditTime(LocalDateTime.now());
        updateById(loan);

        if (APPROVED.equals(auditStatus) && !APPROVED.equals(oldStatus)) {
            Account account = getNormalAccount(loan.getAccountId());
            disburseLoan(account, loan, "人工审核通过放款");
        }
        loanAuditLogService.record(loanId, auditStatus, loan.getAuditReason());
        return loan;
    }

    private AuditDecision decideAuditResult(CreditAssessment assessment,
                                            BigDecimal loanAmount,
                                            BigDecimal maxLoanAmount,
                                            BigDecimal debtRatio) {
        if (assessment.getOverdueCount() != null && assessment.getOverdueCount() > 3) {
            return new AuditDecision(REJECTED, "存在严重逾期记录");
        }
        if (debtRatio.compareTo(MAX_DEBT_RATIO) > 0) {
            return new AuditDecision(REJECTED, "当前负债率过高，无法申请贷款");
        }
        if ("D".equals(assessment.getCreditLevel())) {
            return new AuditDecision(REJECTED, "信用等级D风险过高，拒绝贷款");
        }
        if (loanAmount.compareTo(maxLoanAmount) > 0) {
            return new AuditDecision(REJECTED, "申请金额超过当前信用等级允许额度");
        }
        if ("C".equals(assessment.getCreditLevel())) {
            return new AuditDecision(PENDING_REVIEW, "信用等级C需要人工审核");
        }
        if ("A".equals(assessment.getCreditLevel())) {
            return new AuditDecision(APPROVED, "信用等级A自动通过");
        }
        return new AuditDecision(APPROVED, "信用等级B自动通过");
    }

    private void disburseLoan(Account account, Loan loan, String remark) {
        BigDecimal beforeBalance = account.getBalance();
        BigDecimal balanceAfter = beforeBalance.add(loan.getLoanAmount());
        account.setBalance(balanceAfter);
        accountMapper.updateById(account);
        createTransactionRecord(account.getId(), loan.getLoanId(), LOAN, loan.getLoanAmount(), beforeBalance, balanceAfter, remark);
    }

    private Account getNormalAccount(Long accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("账户ID不能为空");
        }
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("账户不存在");
        }
        if (account.getStatus() == null || account.getStatus() != 1) {
            throw new IllegalArgumentException("账户状态异常，无法办理贷款业务");
        }
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        return account;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("贷款金额必须大于0");
        }
    }

    private void validateInterestRate(BigDecimal interestRate) {
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("贷款利率不能小于0");
        }
    }

    private void validateAuditStatus(String auditStatus) {
        if (!PENDING_REVIEW.equals(auditStatus) && !APPROVED.equals(auditStatus) && !REJECTED.equals(auditStatus)) {
            throw new IllegalArgumentException("审批状态只能是PENDING_REVIEW、APPROVED或REJECTED");
        }
    }

    private String resolveAuditStatus(Loan loan) {
        return loan.getAuditStatus() == null ? APPROVED : loan.getAuditStatus();
    }

    private BigDecimal calculateRepayAmount(Loan loan) {
        BigDecimal rate = loan.getInterestRate() == null ? BigDecimal.ZERO : loan.getInterestRate();
        return loan.getLoanAmount()
                .multiply(BigDecimal.ONE.add(rate))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void createTransactionRecord(Long accountId, Long loanId, String type,
                                         BigDecimal amount, BigDecimal beforeBalance,
                                         BigDecimal balanceAfter, String remark) {
        TransactionRecord record = new TransactionRecord();
        record.setAccountId(accountId);
        record.setLoanId(loanId);
        record.setTransactionNo(generateTransactionNo(type));
        record.setTransactionType(type);
        record.setAmount(amount);
        record.setBeforeBalance(beforeBalance);
        record.setBalanceAfter(balanceAfter);
        record.setRemark(remark);
        record.setTransactionTime(LocalDateTime.now());
        transactionRecordMapper.insert(record);
    }

    private String generateTransactionNo(String type) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return type + time + random;
    }

    private record AuditDecision(String auditStatus, String auditReason) {
    }
}
