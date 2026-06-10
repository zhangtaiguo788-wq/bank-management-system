package com.bank.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bank.entity.LoanAuditLog;
import com.bank.mapper.LoanAuditLogMapper;
import com.bank.service.LoanAuditLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LoanAuditLogServiceImpl extends ServiceImpl<LoanAuditLogMapper, LoanAuditLog>
        implements LoanAuditLogService {

    @Override
    public void record(Long loanId, String auditResult, String auditReason) {
        LoanAuditLog log = new LoanAuditLog();
        log.setLoanId(loanId);
        log.setAuditResult(auditResult);
        log.setAuditReason(auditReason);
        log.setCreateTime(LocalDateTime.now());
        save(log);
    }
}
