package com.bank.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bank.entity.OperationLog;

public interface OperationLogService extends IService<OperationLog> {

    void saveLog(OperationLog operationLog);
}
