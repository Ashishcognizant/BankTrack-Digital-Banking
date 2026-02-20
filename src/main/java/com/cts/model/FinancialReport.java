package com.cts.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "financial_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    // Metrics
    private Long totalTransactions;
    private Double totalAmount;      // Optional but useful
    private Long fraudAlerts;

    // Metadata
    private LocalDateTime generatedDate;
    private LocalDateTime periodStart;
    private LocalDateTime periodEnd;
}