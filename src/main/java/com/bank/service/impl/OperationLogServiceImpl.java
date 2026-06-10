package com.bank.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bank.entity.OperationLog;
import com.bank.mapper.OperationLogMapper;
import com.bank.service.OperationLogService;
import org.springframework.stereotype.Service;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog>
        implements OperationLogService {

    @Override
    public void saveLog(OperationLog operationLog) {
        save(operationLog);
    }
}
