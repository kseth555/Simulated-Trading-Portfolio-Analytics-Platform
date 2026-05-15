package com.tradingsim.platform.portfolio.dto;

import java.math.BigDecimal;

public record HoldingResponse(
        String symbol,
        BigDecimal quantity,
        BigDecimal avgPrice,
        BigDecimal currentPrice,
        BigDecimal marketValue,
        BigDecimal unrealizedPnl
) {
}
