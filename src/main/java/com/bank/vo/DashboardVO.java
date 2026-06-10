package com.bank.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardVO {

    private Long totalAccount;

    private BigDecimal totalDeposit;

    private BigDecimal totalLoan;

    private Long totalTransaction;
}
