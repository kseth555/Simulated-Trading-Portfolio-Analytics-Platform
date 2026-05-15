package com.tradingsim.platform.aggregation.dto;

import com.tradingsim.platform.analytics.dto.AnalyticsReportResponse;
import com.tradingsim.platform.newsai.dto.NewsInsightResponse;
import com.tradingsim.platform.portfolio.dto.PortfolioSummaryResponse;
import com.tradingsim.platform.strategy.dto.StrategySignalResponse;

public record DecisionSupportResponse(
        PortfolioSummaryResponse portfolio,
        AnalyticsReportResponse analytics,
        StrategySignalResponse strategy,
        NewsInsightResponse newsAi
) {
}
