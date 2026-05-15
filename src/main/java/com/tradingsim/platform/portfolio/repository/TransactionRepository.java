package com.tradingsim.platform.portfolio.repository;

import com.tradingsim.platform.portfolio.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByPortfolioIdOrderByExecutedAtAsc(Long portfolioId);
}
