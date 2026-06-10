package com.bank.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bank.entity.TransactionRecord;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionRecordService extends IService<TransactionRecord> {

    TransactionRecord deposit(String accountNo, BigDecimal amount, String remark);

    TransactionRecord withdraw(String accountNo, BigDecimal amount, String remark);

    List<TransactionRecord> listByAccountNo(String accountNo);
}
