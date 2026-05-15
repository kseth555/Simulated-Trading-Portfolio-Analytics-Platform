package com.tradingsim.platform.portfolio.dto;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioSummaryResponse(
        Long portfolioId,
        BigDecimal totalValue,
        BigDecimal totalCost,
        BigDecimal totalPnl,
        List<HoldingResponse> holdings
) {
}
