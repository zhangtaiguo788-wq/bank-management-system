package com.bank.controller;

import com.bank.common.LogRecord;
import com.bank.common.Result;
import lombok.Data;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    @LogRecord(module = "用户登录", operation = "登录")
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            return Result.fail("用户名或密码不能为空");
        }
        if (!"user".equals(request.getUsername()) || !"123456".equals(request.getPassword())) {
            return Result.fail("用户名或密码错误");
        }
        return Result.success("登录成功");
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
