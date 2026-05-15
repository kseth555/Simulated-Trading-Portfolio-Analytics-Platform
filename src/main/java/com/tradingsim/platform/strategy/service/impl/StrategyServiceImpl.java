package com.tradingsim.platform.strategy.service.impl;

import com.tradingsim.platform.analytics.dto.AnalyticsReportResponse;
import com.tradingsim.platform.analytics.service.AnalyticsService;
import com.tradingsim.platform.portfolio.dto.HoldingResponse;
import com.tradingsim.platform.portfolio.dto.PortfolioSummaryResponse;
import com.tradingsim.platform.portfolio.service.PortfolioService;
import com.tradingsim.platform.strategy.dto.StrategySignalResponse;
import com.tradingsim.platform.strategy.service.StrategyService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class StrategyServiceImpl implements StrategyService {

    private static final BigDecimal VOLATILITY_HIGH = new BigDecimal("0.03");
    private static final BigDecimal DRAWDOWN_HIGH = new BigDecimal("0.20");
    private static final BigDecimal CONCENTRATION_HIGH = new BigDecimal("0.50");

    private final AnalyticsService analyticsService;
    private final PortfolioService portfolioService;

    public StrategyServiceImpl(AnalyticsService analyticsService, PortfolioService portfolioService) {
        this.analyticsService = analyticsService;
        this.portfolioService = portfolioService;
    }

    @Override
    public StrategySignalResponse evaluate(Long userId, Long portfolioId, String symbol) {
        AnalyticsReportResponse analytics = analyticsService.analyzeSymbol(symbol);
        PortfolioSummaryResponse portfolio = portfolioService.getSummary(userId, portfolioId);

        BigDecimal concentration = concentrationRatio(portfolio, symbol);

        String risk = "LOW";
        String suggestion = "Maintain current allocation";

        if (analytics.volatility().compareTo(VOLATILITY_HIGH) > 0
                || analytics.maxDrawdown().compareTo(DRAWDOWN_HIGH) > 0) {
            risk = "HIGH";
            suggestion = "Reduce position size and tighten risk limits";
        }

        if (concentration.compareTo(CONCENTRATION_HIGH) > 0) {
            risk = "HIGH";
            suggestion = "Diversify holdings to reduce concentration risk";
        }

        return new StrategySignalResponse(
                risk,
                suggestion,
                analytics.volatility(),
                analytics.maxDrawdown(),
                concentration
        );
    }

    private BigDecimal concentrationRatio(PortfolioSummaryResponse portfolio, String symbol) {
        if (portfolio.totalValue().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal symbolValue = portfolio.holdings().stream()
                .filter(h -> h.symbol().equalsIgnoreCase(symbol))
                .map(HoldingResponse::marketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return symbolValue.divide(portfolio.totalValue(), 6, RoundingMode.HALF_UP);
    }
}
