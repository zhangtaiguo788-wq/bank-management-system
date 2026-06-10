package com.bank.service;

import com.bank.vo.ChartItemVO;
import com.bank.vo.DashboardVO;
import com.bank.vo.MonthlyTransactionVO;

import java.util.List;

public interface DashboardService {

    DashboardVO getSummary();

    List<MonthlyTransactionVO> getMonthlyTransaction();

    List<ChartItemVO> getDepositLoan();

    List<ChartItemVO> getCreditLevelDistribution();

    List<ChartItemVO> getLoanAuditStatus();
}
