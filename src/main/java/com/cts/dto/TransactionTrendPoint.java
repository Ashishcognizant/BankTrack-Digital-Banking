package com.cts.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionTrendPoint {
    private LocalDate date;
    private long count;
    private double totalAmount;

    // breakdown by type
    private long deposits;
    private long withdrawals;
    private long transfers;
}