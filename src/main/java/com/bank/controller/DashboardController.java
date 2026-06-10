package com.bank.controller;

import com.bank.common.Result;
import com.bank.service.DashboardService;
import com.bank.vo.ChartItemVO;
import com.bank.vo.DashboardVO;
import com.bank.vo.MonthlyTransactionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public Result<DashboardVO> summary() {
        return Result.success(dashboardService.getSummary());
    }

    @GetMapping("/monthlyTransaction")
    public Result<List<MonthlyTransactionVO>> monthlyTransaction() {
        return Result.success(dashboardService.getMonthlyTransaction());
    }

    @GetMapping("/depositLoan")
    public Result<List<ChartItemVO>> depositLoan() {
        return Result.success(dashboardService.getDepositLoan());
    }

    @GetMapping("/creditLevelDistribution")
    public Result<List<ChartItemVO>> creditLevelDistribution() {
        return Result.success(dashboardService.getCreditLevelDistribution());
    }

    @GetMapping("/loanAuditStatus")
    public Result<List<ChartItemVO>> loanAuditStatus() {
        return Result.success(dashboardService.getLoanAuditStatus());
    }
}
