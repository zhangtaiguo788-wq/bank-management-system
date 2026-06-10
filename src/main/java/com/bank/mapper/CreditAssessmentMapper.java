package com.bank.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bank.entity.CreditAssessment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CreditAssessmentMapper extends BaseMapper<CreditAssessment> {

    CreditAssessment selectLatestByAccountId(@Param("accountId") Long accountId);
}
