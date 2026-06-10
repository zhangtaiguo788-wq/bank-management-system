package com.bank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bank.entity.Account;
import com.bank.entity.TransactionRecord;
import com.bank.mapper.AccountMapper;
import com.bank.mapper.TransactionRecordMapper;
import com.bank.service.AccountService;
import com.bank.service.TransactionRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionRecordServiceImpl extends ServiceImpl<TransactionRecordMapper, TransactionRecord>
        implements TransactionRecordService {

    private static final String DEPOSIT = "DEPOSIT";
    private static final String WITHDRAW = "WITHDRAW";

    private final AccountService accountService;
    private final AccountMapper accountMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransactionRecord deposit(String accountNo, BigDecimal amount, String remark) {
        validateAmount(amount);
        Account account = getNormalAccount(accountNo);

        BigDecimal beforeBalance = account.getBalance();
        BigDecimal balanceAfter = beforeBalance.add(amount);
        account.setBalance(balanceAfter);
        accountMapper.updateById(account);

        return createRecord(account.getId(), null, DEPOSIT, amount, beforeBalance, balanceAfter, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransactionRecord withdraw(String accountNo, BigDecimal amount, String remark) {
        validateAmount(amount);
        Account account = getNormalAccount(accountNo);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("余额不足，当前余额：" + account.getBalance());
        }

        BigDecimal beforeBalance = account.getBalance();
        BigDecimal balanceAfter = beforeBalance.subtract(amount);
        account.setBalance(balanceAfter);
        accountMapper.updateById(account);

        return createRecord(account.getId(), null, WITHDRAW, amount, beforeBalance, balanceAfter, remark);
    }

    @Override
    public List<TransactionRecord> listByAccountNo(String accountNo) {
        Account account = accountService.getByAccountNo(accountNo);
        if (account == null) {
            throw new IllegalArgumentException("账户不存在");
        }
        LambdaQueryWrapper<TransactionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransactionRecord::getAccountId, account.getId())
                .orderByDesc(TransactionRecord::getTransactionTime);
        return list(wrapper);
    }

    private Account getNormalAccount(String accountNo) {
        if (!StringUtils.hasText(accountNo)) {
            throw new IllegalArgumentException("账户号不能为空");
        }
        Account account = accountService.getByAccountNo(accountNo);
        if (account == null) {
            throw new IllegalArgumentException("账户不存在");
        }
        if (account.getStatus() == null || account.getStatus() != 1) {
            throw new IllegalArgumentException("账户状态异常，无法交易");
        }
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        return account;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("交易金额必须大于0");
        }
    }

    private TransactionRecord createRecord(Long accountId, Long loanId, String type,
                                           BigDecimal amount, BigDecimal beforeBalance,
                                           BigDecimal balanceAfter, String remark) {
        TransactionRecord record = new TransactionRecord();
        record.setAccountId(accountId);
        record.setLoanId(loanId);
        record.setTransactionNo(generateTransactionNo(type));
        record.setTransactionType(type);
        record.setAmount(amount);
        record.setBeforeBalance(beforeBalance);
        record.setBalanceAfter(balanceAfter);
        record.setRemark(remark);
        record.setTransactionTime(LocalDateTime.now());
        save(record);
        return record;
    }

    private String generateTransactionNo(String type) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return type + time + random;
    }
}
