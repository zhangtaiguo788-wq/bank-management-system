package com.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("transaction_record")
public class TransactionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long accountId;

    private Long loanId;

    private String transactionNo;

    private String transactionType;

    private BigDecimal amount;

    private BigDecimal beforeBalance;

    private BigDecimal balanceAfter;

    private String remark;

    private LocalDateTime transactionTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
