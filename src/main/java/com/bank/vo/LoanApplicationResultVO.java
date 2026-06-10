package com.bank.vo;

import com.bank.entity.CreditAssessment;
import com.bank.entity.Loan;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanApplicationResultVO {

    private Loan loan;

    private CreditAssessment creditAssessment;

    private BigDecimal maxLoanAmount;

    private BigDecimal debtRatio;

    private String auditResult;

    private String auditReason;
}
