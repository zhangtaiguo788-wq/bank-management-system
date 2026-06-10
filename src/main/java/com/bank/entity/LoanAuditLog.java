package com.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("loan_audit_log")
public class LoanAuditLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long loanId;

    private String auditResult;

    private String auditReason;

    private LocalDateTime createTime;
}
