package com.bank.mapper;

import com.bank.vo.ChartItemVO;
import com.bank.vo.DashboardVO;
import com.bank.vo.MonthlyTransactionVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DashboardMapper {

    DashboardVO selectSummary();

    List<MonthlyTransactionVO> selectMonthlyTransaction();

    List<ChartItemVO> selectDepositLoan();

    List<ChartItemVO> selectCreditLevelDistribution();

    List<ChartItemVO> selectLoanAuditStatus();
}
