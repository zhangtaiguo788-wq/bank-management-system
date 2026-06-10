package com.bank.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bank.entity.LoanAuditLog;

public interface LoanAuditLogService extends IService<LoanAuditLog> {

    void record(Long loanId, String auditResult, String auditReason);
}
