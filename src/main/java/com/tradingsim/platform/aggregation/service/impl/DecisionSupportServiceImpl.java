package com.tradingsim.platform.aggregation.service.impl;

import com.tradingsim.platform.aggregation.dto.DecisionSupportResponse;
import com.tradingsim.platform.aggregation.service.DecisionSupportService;
import com.tradingsim.platform.analytics.dto.AnalyticsReportResponse;
import com.tradingsim.platform.analytics.service.AnalyticsService;
import com.tradingsim.platform.newsai.dto.NewsInsightResponse;
import com.tradingsim.platform.newsai.service.NewsAiService;
import com.tradingsim.platform.portfolio.dto.PortfolioSummaryResponse;
import com.tradingsim.platform.portfolio.service.PortfolioService;
import com.tradingsim.platform.strategy.dto.StrategySignalResponse;
import com.tradingsim.platform.strategy.service.StrategyService;
import org.springframework.stereotype.Service;

@Service
public class DecisionSupportServiceImpl implements DecisionSupportService {

    private final PortfolioService portfolioService;
    private final AnalyticsService analyticsService;
    private final StrategyService strategyService;
    private final NewsAiService newsAiService;

    public DecisionSupportServiceImpl(PortfolioService portfolioService,
                                      AnalyticsService analyticsService,
                                      StrategyService strategyService,
                                      NewsAiService newsAiService) {
        this.portfolioService = portfolioService;
        this.analyticsService = analyticsService;
        this.strategyService = strategyService;
        this.newsAiService = newsAiService;
    }

    @Override
    public DecisionSupportResponse getDecisionSupport(Long userId, Long portfolioId, String symbol) {
        PortfolioSummaryResponse portfolio = portfolioService.getSummary(userId, portfolioId);
        AnalyticsReportResponse analytics = analyticsService.analyzeSymbol(symbol);
        StrategySignalResponse strategy = strategyService.evaluate(userId, portfolioId, symbol);
        NewsInsightResponse newsAi = newsAiService.getInsights(symbol);

        return new DecisionSupportResponse(portfolio, analytics, strategy, newsAi);
    }
}
