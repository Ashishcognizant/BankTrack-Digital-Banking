package com.cts.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialReportRequest {

    @NotNull(message = "from is required")
    private LocalDateTime from;

    @NotNull(message = "to is required")
    private LocalDateTime to;

    // Transactions >= threshold are considered as fraud alerts (simple heuristic)
    private Double fraudAmountThreshold; // optional; default will be applied if null
}