package com.bank.service.impl;

import com.bank.mapper.DashboardMapper;
import com.bank.service.DashboardService;
import com.bank.vo.ChartItemVO;
import com.bank.vo.DashboardVO;
import com.bank.vo.MonthlyTransactionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    @Override
    public DashboardVO getSummary() {
        return dashboardMapper.selectSummary();
    }

    @Override
    public List<MonthlyTransactionVO> getMonthlyTransaction() {
        return dashboardMapper.selectMonthlyTransaction();
    }

    @Override
    public List<ChartItemVO> getDepositLoan() {
        return dashboardMapper.selectDepositLoan();
    }

    @Override
    public List<ChartItemVO> getCreditLevelDistribution() {
        return dashboardMapper.selectCreditLevelDistribution();
    }

    @Override
    public List<ChartItemVO> getLoanAuditStatus() {
        return dashboardMapper.selectLoanAuditStatus();
    }
}
