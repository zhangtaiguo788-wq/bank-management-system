package com.bank.service.impl;

import com.alibaba.excel.EasyExcel;
import com.bank.mapper.TransactionRecordMapper;
import com.bank.service.TransactionExportService;
import com.bank.vo.TransactionExportVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionExportServiceImpl implements TransactionExportService {

    private final TransactionRecordMapper transactionRecordMapper;

    @Override
    public void export(String accountNo, LocalDate startDate, LocalDate endDate, HttpServletResponse response) {
        LocalDateTime startTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endTime = endDate == null ? null : LocalDateTime.of(endDate, LocalTime.MAX);
        String queryAccountNo = StringUtils.hasText(accountNo) ? accountNo : null;

        List<TransactionExportVO> data = transactionRecordMapper.selectExportList(queryAccountNo, startTime, endTime);
        String fileName = URLEncoder.encode("交易流水.xlsx", StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

        try {
            EasyExcel.write(response.getOutputStream(), TransactionExportVO.class)
                    .sheet("交易流水")
                    .doWrite(data);
        } catch (IOException e) {
            throw new IllegalStateException("导出交易流水失败", e);
        }
    }
}
