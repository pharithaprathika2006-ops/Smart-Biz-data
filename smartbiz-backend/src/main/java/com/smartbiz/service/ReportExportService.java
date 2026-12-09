package com.smartbiz.service;

import java.time.LocalDate;

public interface ReportExportService {
    byte[] exportReport(String module, String format, LocalDate startDate, LocalDate endDate, Long departmentId);
}
