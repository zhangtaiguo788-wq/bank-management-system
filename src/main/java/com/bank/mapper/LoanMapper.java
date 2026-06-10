package com.bank.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bank.entity.Loan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

@Mapper
public interface LoanMapper extends BaseMapper<Loan> {

    BigDecimal sumActiveLoanAmount(@Param("accountId") Long accountId);

    Integer countHistoricalLoans(@Param("accountId") Long accountId);
}
