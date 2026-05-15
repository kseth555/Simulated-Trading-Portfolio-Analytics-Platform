package com.tradingsim.platform.analytics.dto;

import java.math.BigDecimal;

public record AnalyticsReportResponse(
        String symbol,
        BigDecimal movingAverage,
        BigDecimal volatility,
        BigDecimal maxDrawdown,
        BigDecimal sharpeRatio
) {
}
