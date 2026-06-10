package com.bank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bank.entity.Account;
import com.bank.mapper.AccountMapper;
import com.bank.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Account createAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("账户信息不能为空");
        }
        if (!StringUtils.hasText(account.getAccountNo())) {
            throw new IllegalArgumentException("账户号不能为空");
        }
        if (getByAccountNo(account.getAccountNo()) != null) {
            throw new IllegalArgumentException("账户号已存在");
        }
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        if (!StringUtils.hasText(account.getAccountType())) {
            account.setAccountType("SAVINGS");
        }
        if (account.getStatus() == null) {
            account.setStatus(1);
        }
        if (account.getOpenDate() == null) {
            account.setOpenDate(LocalDate.now());
        }
        save(account);
        return account;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Account updateAccount(Account account) {
        if (account == null || account.getId() == null) {
            throw new IllegalArgumentException("账户ID不能为空");
        }
        Account oldAccount = getById(account.getId());
        if (oldAccount == null) {
            throw new IllegalArgumentException("账户不存在");
        }
        if (StringUtils.hasText(account.getAccountNo())) {
            Account sameNoAccount = getByAccountNo(account.getAccountNo());
            if (sameNoAccount != null && !sameNoAccount.getId().equals(account.getId())) {
                throw new IllegalArgumentException("账户号已存在");
            }
        }
        updateById(account);
        return getById(account.getId());
    }

    @Override
    public List<Account> queryAccounts(String accountNo, String accountName, Integer status) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(accountNo), Account::getAccountNo, accountNo)
                .like(StringUtils.hasText(accountName), Account::getAccountName, accountName)
                .eq(status != null, Account::getStatus, status)
                .orderByDesc(Account::getCreateTime);
        return list(wrapper);
    }

    @Override
    public Account getByAccountNo(String accountNo) {
        if (!StringUtils.hasText(accountNo)) {
            return null;
        }
        return lambdaQuery()
                .eq(Account::getAccountNo, accountNo)
                .last("LIMIT 1")
                .one();
    }
}
