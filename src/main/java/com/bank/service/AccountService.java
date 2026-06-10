package com.bank.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bank.entity.Account;

import java.util.List;

public interface AccountService extends IService<Account> {

    Account createAccount(Account account);

    Account updateAccount(Account account);

    List<Account> queryAccounts(String accountNo, String accountName, Integer status);

    Account getByAccountNo(String accountNo);
}
