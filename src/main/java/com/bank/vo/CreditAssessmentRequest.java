package com.bank.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreditAssessmentRequest {

    private Long accountId;

    private BigDecimal monthlyIncome;

    private Integer age;

    private Integer workYears;

    private Integer historicalLoanCount;

    private Integer overdueCount;
}
