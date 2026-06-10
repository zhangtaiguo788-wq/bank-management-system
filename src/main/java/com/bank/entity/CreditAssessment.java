package com.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("credit_assessment")
public class CreditAssessment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long accountId;

    private Integer creditScore;

    private BigDecimal monthlyIncome;

    private BigDecimal existingDebt;

    private Integer overdueCount;

    private Integer age;

    private Integer workYears;

    private Integer historicalLoanCount;

    private String creditLevel;

    private LocalDateTime assessmentTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
