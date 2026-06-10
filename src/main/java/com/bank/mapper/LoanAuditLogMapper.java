package com.bank.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bank.entity.LoanAuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoanAuditLogMapper extends BaseMapper<LoanAuditLog> {
}
