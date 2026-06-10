package com.bank.controller;

import com.bank.common.Result;
import com.bank.common.LogRecord;
import com.bank.entity.Account;
import com.bank.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @LogRecord(module = "账户管理", operation = "开户")
    public Result<Account> create(@RequestBody Account account) {
        try {
            return Result.success(accountService.createAccount(account));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean removed = accountService.removeById(id);
        if (!removed) {
            return Result.fail("账户不存在或删除失败");
        }
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Account> update(@PathVariable Long id, @RequestBody Account account) {
        try {
            account.setId(id);
            return Result.success(accountService.updateAccount(account));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<Account>> list(@RequestParam(required = false) String accountNo,
                                      @RequestParam(required = false) String accountName,
                                      @RequestParam(required = false) Integer status) {
        return Result.success(accountService.queryAccounts(accountNo, accountName, status));
    }

    @GetMapping("/{id}")
    public Result<Account> getById(@PathVariable Long id) {
        Account account = accountService.getById(id);
        if (account == null) {
            return Result.fail("账户不存在");
        }
        return Result.success(account);
    }

    @GetMapping("/no/{accountNo}")
    public Result<Account> getByAccountNo(@PathVariable String accountNo) {
        Account account = accountService.getByAccountNo(accountNo);
        if (account == null) {
            return Result.fail("账户不存在");
        }
        return Result.success(account);
    }
}
