package com.tradingsim.platform.strategy.dto;

import java.math.BigDecimal;

public record StrategySignalResponse(
        String riskLevel,
        String suggestion,
        BigDecimal volatility,
        BigDecimal maxDrawdown,
        BigDecimal concentrationRatio
) {
}
