package com.bank.config;

import com.bank.common.LogRecord;
import com.bank.common.Result;
import com.bank.entity.OperationLog;
import com.bank.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private static final String SUCCESS = "SUCCESS";
    private static final String FAIL = "FAIL";

    private final OperationLogService operationLogService;

    @Around("@annotation(com.bank.common.LogRecord)")
    public Object recordLog(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable throwable) {
            error = throwable;
            throw throwable;
        } finally {
            saveOperationLog(joinPoint, result, error, System.currentTimeMillis() - start);
        }
    }

    private void saveOperationLog(ProceedingJoinPoint joinPoint, Object result, Throwable error, long costTime) {
        try {
            LogRecord logRecord = getLogRecord(joinPoint);
            HttpServletRequest request = getRequest();

            OperationLog operationLog = new OperationLog();
            operationLog.setUserId(getUserId(request));
            operationLog.setUsername(getUsername(request, joinPoint));
            operationLog.setModule(logRecord.module());
            operationLog.setOperation(logRecord.operation());
            operationLog.setRequestMethod(request == null ? null : request.getMethod());
            operationLog.setRequestUri(request == null ? null : request.getRequestURI());
            operationLog.setIpAddress(getIpAddress(request));
            operationLog.setCostTime(costTime);
            operationLog.setResult(getResult(result, error));
            operationLog.setErrorMessage(getErrorMessage(result, error));
            operationLog.setCreateTime(LocalDateTime.now());
            operationLogService.saveLog(operationLog);
        } catch (Exception ignored) {
            // 日志记录不能影响主业务流程。
        }
    }

    private LogRecord getLogRecord(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return method.getAnnotation(LogRecord.class);
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    private Long getUserId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String userId = request.getHeader("X-User-Id");
        if (!StringUtils.hasText(userId)) {
            return null;
        }
        try {
            return Long.parseLong(userId);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String getUsername(HttpServletRequest request, ProceedingJoinPoint joinPoint) {
        if (request != null) {
            String username = request.getHeader("X-Username");
            if (StringUtils.hasText(username)) {
                return username;
            }
        }
        for (Object arg : joinPoint.getArgs()) {
            String username = getUsernameFromArg(arg);
            if (StringUtils.hasText(username)) {
                return username;
            }
        }
        return "anonymous";
    }

    private String getUsernameFromArg(Object arg) {
        if (arg == null) {
            return null;
        }
        try {
            Method method = arg.getClass().getMethod("getUsername");
            Object value = method.invoke(arg);
            return value == null ? null : value.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private String getIpAddress(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String getResult(Object result, Throwable error) {
        if (error != null) {
            return FAIL;
        }
        if (result instanceof Result<?> apiResult && apiResult.getCode() != null && apiResult.getCode() != 200) {
            return FAIL;
        }
        return SUCCESS;
    }

    private String getErrorMessage(Object result, Throwable error) {
        if (error != null) {
            return error.getMessage();
        }
        if (result instanceof Result<?> apiResult && apiResult.getCode() != null && apiResult.getCode() != 200) {
            return apiResult.getMessage();
        }
        return null;
    }
}
