package com.tradingsim.platform.portfolio.dto;

import com.tradingsim.platform.common.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TradeResponse(
        Long transactionId,
        Long portfolioId,
        String symbol,
        BigDecimal quantity,
        BigDecimal executedPrice,
        BigDecimal totalAmount,
        TransactionType type,
        Instant executedAt
) {
}
