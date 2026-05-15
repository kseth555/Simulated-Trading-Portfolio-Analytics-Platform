package com.tradingsim.platform.marketdata.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StockDetailResponse(
        String symbol,
        String name,
        String exchange,
        String currency,
        BigDecimal currentPrice,
        BigDecimal previousClose,
        BigDecimal dayHigh,
        BigDecimal dayLow,
        String source,
        Instant timestamp
) {
}
