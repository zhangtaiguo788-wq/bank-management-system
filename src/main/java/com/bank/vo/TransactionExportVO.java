package com.bank.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionExportVO {

    @ExcelProperty("交易ID")
    private Long transactionId;

    @ExcelProperty("账户号")
    private String accountNo;

    @ExcelProperty("交易类型")
    private String transactionType;

    @ExcelProperty("交易金额")
    private BigDecimal amount;

    @ExcelProperty("交易前余额")
    private BigDecimal beforeBalance;

    @ExcelProperty("交易后余额")
    private BigDecimal afterBalance;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
