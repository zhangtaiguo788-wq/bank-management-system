package com.bank.vo;

import com.bank.entity.CreditAssessment;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreditAssessmentSummaryVO {

    private CreditAssessment assessment;

    private BigDecimal maxLoanAmount;

    private BigDecimal debtRatio;
}
