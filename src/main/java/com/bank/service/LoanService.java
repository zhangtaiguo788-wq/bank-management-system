package com.bank.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bank.entity.Loan;
import com.bank.vo.CreditAssessmentRequest;
import com.bank.vo.LoanApplicationResultVO;

import java.math.BigDecimal;
import java.util.List;

public interface LoanService extends IService<Loan> {

    LoanApplicationResultVO applyLoan(Long accountId,
                                      BigDecimal loanAmount,
                                      BigDecimal interestRate,
                                      CreditAssessmentRequest assessmentRequest);

    List<Loan> listLoans(Long accountId, Integer repayStatus, String auditStatus);

    Loan repayLoan(Long loanId);

    Loan updateRepayStatus(Long loanId, Integer repayStatus);

    Loan updateAuditStatus(Long loanId, String auditStatus, String auditReason);
}
