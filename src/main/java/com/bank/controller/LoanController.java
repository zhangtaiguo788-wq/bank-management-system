package com.bank.controller;

import com.bank.common.LogRecord;
import com.bank.common.Result;
import com.bank.entity.Loan;
import com.bank.service.LoanService;
import com.bank.vo.CreditAssessmentRequest;
import com.bank.vo.LoanApplicationResultVO;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @LogRecord(module = "贷款管理", operation = "贷款申请")
    public Result<LoanApplicationResultVO> applyLoan(@RequestBody ApplyLoanRequest request) {
        try {
            CreditAssessmentRequest assessmentRequest = new CreditAssessmentRequest();
            assessmentRequest.setAccountId(request.getAccountId());
            assessmentRequest.setMonthlyIncome(request.getMonthlyIncome());
            assessmentRequest.setAge(request.getAge());
            assessmentRequest.setWorkYears(request.getWorkYears());
            assessmentRequest.setHistoricalLoanCount(request.getHistoricalLoanCount());
            assessmentRequest.setOverdueCount(request.getOverdueCount());
            return Result.success(loanService.applyLoan(
                    request.getAccountId(),
                    request.getLoanAmount(),
                    request.getInterestRate(),
                    assessmentRequest
            ));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<Loan>> listLoans(@RequestParam(required = false) Long accountId,
                                        @RequestParam(required = false) Integer repayStatus,
                                        @RequestParam(required = false) String auditStatus) {
        return Result.success(loanService.listLoans(accountId, repayStatus, auditStatus));
    }

    @GetMapping("/{loanId}")
    public Result<Loan> getLoan(@PathVariable Long loanId) {
        Loan loan = loanService.getById(loanId);
        if (loan == null) {
            return Result.fail("贷款记录不存在");
        }
        return Result.success(loan);
    }

    @PostMapping("/{loanId}/repay")
    @LogRecord(module = "贷款管理", operation = "还款")
    public Result<Loan> repayLoan(@PathVariable Long loanId) {
        try {
            return Result.success(loanService.repayLoan(loanId));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PatchMapping("/{loanId}/status")
    public Result<Loan> updateRepayStatus(@PathVariable Long loanId,
                                          @RequestBody UpdateStatusRequest request) {
        try {
            return Result.success(loanService.updateRepayStatus(loanId, request.getRepayStatus()));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PatchMapping("/{loanId}/audit-status")
    @LogRecord(module = "贷款管理", operation = "贷款审批")
    public Result<Loan> updateAuditStatus(@PathVariable Long loanId,
                                          @RequestBody UpdateAuditStatusRequest request) {
        try {
            return Result.success(loanService.updateAuditStatus(
                    loanId,
                    request.getAuditStatus(),
                    request.getAuditReason()
            ));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Data
    public static class ApplyLoanRequest {
        private Long accountId;
        private BigDecimal loanAmount;
        private BigDecimal interestRate;
        private BigDecimal monthlyIncome;
        private Integer age;
        private Integer workYears;
        private Integer historicalLoanCount;
        private Integer overdueCount;
    }

    @Data
    public static class UpdateStatusRequest {
        private Integer repayStatus;
    }

    @Data
    public static class UpdateAuditStatusRequest {
        private String auditStatus;
        private String auditReason;
    }
}
