package com.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("loan")
public class Loan {

    @TableId(value = "loan_id", type = IdType.AUTO)
    private Long loanId;

    private Long accountId;

    private BigDecimal loanAmount;

    private BigDecimal interestRate;

    private LocalDate loanDate;

    private Integer repayStatus;

    private String auditStatus;

    private String auditReason;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
