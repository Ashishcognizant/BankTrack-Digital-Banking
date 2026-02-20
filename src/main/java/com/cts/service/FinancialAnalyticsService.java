package com.cts.service;

import com.cts.dto.FinancialReportRequest;
import com.cts.dto.TransactionTrendPoint;
import com.cts.model.FinancialReport;
import com.cts.model.Transaction;
import com.cts.repository.FinancialReportRepository;
import com.cts.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinancialAnalyticsService {

    private final FinancialReportRepository financialReportRepository;
    private final TransactionRepository transactionRepository;

    private static final double DEFAULT_FRAUD_THRESHOLD = 100000.0; // adjust as needed

    @Transactional
    public FinancialReport generateCompliance(FinancialReportRequest req) {
        LocalDateTime from = req.getFrom();
        LocalDateTime to = req.getTo();
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' must be <= 'to'");
        }

        double threshold = (req.getFraudAmountThreshold() != null)
                ? req.getFraudAmountThreshold()
                : DEFAULT_FRAUD_THRESHOLD;

        List<Transaction> txns = transactionRepository.findByDateBetween(from, to);

        long totalTransactions = txns.size();
        double totalAmount = txns.stream()
                .map(Transaction::getAmount)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();

        long fraudAlerts = txns.stream()
                .filter(t -> t.getAmount() != null && t.getAmount() >= threshold)
                .count();

        FinancialReport report = FinancialReport.builder()
                .totalTransactions(totalTransactions)
                .totalAmount(totalAmount)
                .fraudAlerts(fraudAlerts)
                .generatedDate(LocalDateTime.now())
                .periodStart(from)
                .periodEnd(to)
                .build();

        return financialReportRepository.save(report);
    }

    public List<FinancialReport> listReports() {
        return financialReportRepository.findAll();
    }

    public FinancialReport getReport(Long id) {
        return financialReportRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + id));
    }

    public List<TransactionTrendPoint> getTrends(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' must be <= 'to'");
        }
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(LocalTime.MAX);

        List<Transaction> txns = transactionRepository.findByDateBetween(start, end);

        Map<LocalDate, List<Transaction>> grouped = txns.stream()
                .collect(Collectors.groupingBy(t -> t.getDate().toLocalDate()));

        return grouped.entrySet().stream()
                .map(e -> {
                    LocalDate day = e.getKey();
                    List<Transaction> list = e.getValue();

                    long count = list.size();
                    double totalAmount = list.stream()
                            .map(Transaction::getAmount)
                            .filter(Objects::nonNull)
                            .mapToDouble(Double::doubleValue)
                            .sum();

                    long deposits = list.stream().filter(t -> "DEPOSIT".equalsIgnoreCase(t.getType())).count();
                    long withdrawals = list.stream().filter(t -> "WITHDRAWAL".equalsIgnoreCase(t.getType())).count();
                    long transfers = list.stream().filter(t -> "TRANSFER".equalsIgnoreCase(t.getType())).count();

                    return TransactionTrendPoint.builder()
                            .date(day)
                            .count(count)
                            .totalAmount(totalAmount)
                            .deposits(deposits)
                            .withdrawals(withdrawals)
                            .transfers(transfers)
                            .build();
                })
                .sorted(Comparator.comparing(TransactionTrendPoint::getDate))
                .toList();
    }
}