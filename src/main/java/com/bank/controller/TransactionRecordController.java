package com.bank.controller;

import com.bank.common.Result;
import com.bank.common.LogRecord;
import com.bank.entity.TransactionRecord;
import com.bank.service.TransactionRecordService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transactions")
public class TransactionRecordController {

    private final TransactionRecordService transactionRecordService;

    @PostMapping("/deposit")
    @LogRecord(module = "账户交易", operation = "存款")
    public Result<TransactionRecord> deposit(@RequestBody AmountRequest request) {
        try {
            return Result.success(transactionRecordService.deposit(
                    request.getAccountNo(),
                    request.getAmount(),
                    request.getRemark()
            ));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/withdraw")
    @LogRecord(module = "账户交易", operation = "取款")
    public Result<TransactionRecord> withdraw(@RequestBody AmountRequest request) {
        try {
            return Result.success(transactionRecordService.withdraw(
                    request.getAccountNo(),
                    request.getAmount(),
                    request.getRemark()
            ));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<TransactionRecord>> listByAccountNo(@RequestParam String accountNo) {
        try {
            return Result.success(transactionRecordService.listByAccountNo(accountNo));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Data
    public static class AmountRequest {
        private String accountNo;
        private BigDecimal amount;
        private String remark;
    }
}
