package com.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("account")
public class Account {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String accountNo;

    private String accountName;

    private String idCard;

    private String phone;

    private String accountType;

    private BigDecimal balance;

    private Integer status;

    private LocalDate openDate;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
