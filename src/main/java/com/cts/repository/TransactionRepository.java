package com.cts.repository;
 
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.cts.model.Transaction;
 
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
	List<Transaction> findByDateBetween(LocalDateTime start, LocalDateTime end);
}