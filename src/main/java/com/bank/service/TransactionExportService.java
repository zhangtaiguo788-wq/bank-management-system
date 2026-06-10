package com.bank.service;

import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDate;

public interface TransactionExportService {

    void export(String accountNo, LocalDate startDate, LocalDate endDate, HttpServletResponse response);
}
