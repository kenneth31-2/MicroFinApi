package com.example.microFin.controllers;

import com.example.microFin.services.impl.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@Tag(name = "Reports & Statistics")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('REPORT_READ')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(reportService.getDashboardStats());
    }

    @GetMapping("/portfolio")
    @Operation(summary = "Get loan portfolio report")
    public ResponseEntity<Map<String, Object>> getPortfolio() {
        return ResponseEntity.ok(reportService.getPortfolioReport());
    }

    @GetMapping("/financial")
    @Operation(summary = "Get financial report by date range")
    public ResponseEntity<Map<String, Object>> getFinancial(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(reportService.getFinancialReport(start, end));
    }
}
