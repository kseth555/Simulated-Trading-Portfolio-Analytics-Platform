package com.tradingsim.platform.marketdata.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PriceQuoteResponse(
        String symbol,
        BigDecimal price,
        Instant timestamp
) {
}
