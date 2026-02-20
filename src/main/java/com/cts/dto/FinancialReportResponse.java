package com.cts.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialReportResponse {

    private Long reportId;
    private Long totalTransactions;
    private Double totalAmount;
    private Long fraudAlerts;
    private String period;       // e.g., "2026-02-01T00:00:00 → 2026-02-19T23:59:59"
    private String generatedAt;  // ISO string
}