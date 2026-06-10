package com.bank.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Data
@Component
@ConfigurationProperties(prefix = "bank.credit-score")
public class CreditScoreProperties {

    private int baseScore = 55;

    private BigDecimal incomeUnit = new BigDecimal("1000");

    private BigDecimal incomeWeight = new BigDecimal("1.2");

    private int incomeMaxBonus = 22;

    private int idealAge = 35;

    private BigDecimal ageWeight = new BigDecimal("0.45");

    private int ageMaxBonus = 10;

    private BigDecimal workYearWeight = new BigDecimal("2.0");

    private int workYearMaxBonus = 14;

    private BigDecimal historicalLoanWeight = new BigDecimal("1.5");

    private int historicalLoanMaxBonus = 8;

    private BigDecimal overduePenalty = new BigDecimal("8.0");

    private BigDecimal debtRatioPenaltyWeight = new BigDecimal("12.0");
}
