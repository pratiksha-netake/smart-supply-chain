package com.smartsupply.controller;

import com.smartsupply.entity.AuditLog;
import com.smartsupply.service.AuditService;
import com.smartsupply.service.DashboardReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class DashboardReportController {

    private final DashboardReportService dashboardReportService;
    private final AuditService auditService;

    public DashboardReportController(DashboardReportService dashboardReportService, AuditService auditService) {
        this.dashboardReportService = dashboardReportService;
        this.auditService = auditService;
    }

    @GetMapping("/dashboard/summary")
    public Map<String, Object> summary() {
        return dashboardReportService.getDashboardSummary();
    }

    @GetMapping("/reports/export/inventory.csv")
    public ResponseEntity<String> exportInventoryCsv() {
        return csvResponse("smartsupply-inventory-report.csv", dashboardReportService.exportInventoryCsv());
    }

    @GetMapping("/reports/export/sales.csv")
    public ResponseEntity<String> exportSalesCsv() {
        return csvResponse("smartsupply-sales-report.csv", dashboardReportService.exportSalesCsv());
    }

    @GetMapping("/reports/export/forecasts.csv")
    public ResponseEntity<String> exportForecastsCsv() {
        return csvResponse("smartsupply-forecasts-report.csv", dashboardReportService.exportForecastsCsv());
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<AuditLog> auditLogs() {
        return auditService.getRecentLogs();
    }

    private ResponseEntity<String> csvResponse(String filename, String content) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
            .body(content);
    }
}
