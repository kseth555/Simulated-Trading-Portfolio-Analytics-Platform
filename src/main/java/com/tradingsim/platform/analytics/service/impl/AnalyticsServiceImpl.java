package com.tradingsim.platform.analytics.service.impl;

import com.tradingsim.platform.analytics.dto.AnalyticsReportResponse;
import com.tradingsim.platform.analytics.service.AnalyticsService;
import com.tradingsim.platform.marketdata.service.MarketDataService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final BigDecimal RISK_FREE_RATE = new BigDecimal("0.0001");

    private final MarketDataService marketDataService;

    public AnalyticsServiceImpl(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @Override
    public AnalyticsReportResponse analyzeSymbol(String symbol) {
        List<BigDecimal> prices = marketDataService.getHistoricalClosePrices(symbol);
        BigDecimal movingAverage = movingAverage(prices);
        BigDecimal volatility = volatility(prices);
        BigDecimal maxDrawdown = maxDrawdown(prices);
        BigDecimal sharpe = sharpeRatio(prices, volatility);

        return new AnalyticsReportResponse(symbol.toUpperCase(), movingAverage, volatility, maxDrawdown, sharpe);
    }

    private BigDecimal movingAverage(List<BigDecimal> prices) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal price : prices) {
            sum = sum.add(price);
        }
        return sum.divide(BigDecimal.valueOf(prices.size()), 6, RoundingMode.HALF_UP);
    }

    private BigDecimal volatility(List<BigDecimal> prices) {
        List<BigDecimal> returns = dailyReturns(prices);
        BigDecimal mean = movingAverage(returns);
        BigDecimal variance = BigDecimal.ZERO;

        for (BigDecimal ret : returns) {
            BigDecimal diff = ret.subtract(mean);
            variance = variance.add(diff.multiply(diff));
        }

        variance = variance.divide(BigDecimal.valueOf(Math.max(returns.size(), 1)), 8, RoundingMode.HALF_UP);
        double stdDev = Math.sqrt(variance.doubleValue());
        return BigDecimal.valueOf(stdDev).setScale(6, RoundingMode.HALF_UP);
    }

    private BigDecimal maxDrawdown(List<BigDecimal> prices) {
        BigDecimal peak = prices.get(0);
        BigDecimal maxDrawdown = BigDecimal.ZERO;

        for (BigDecimal price : prices) {
            if (price.compareTo(peak) > 0) {
                peak = price;
            }
            if (peak.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            BigDecimal drawdown = peak.subtract(price).divide(peak, 8, RoundingMode.HALF_UP);
            if (drawdown.compareTo(maxDrawdown) > 0) {
                maxDrawdown = drawdown;
            }
        }

        return maxDrawdown.setScale(6, RoundingMode.HALF_UP);
    }

    private BigDecimal sharpeRatio(List<BigDecimal> prices, BigDecimal volatility) {
        if (volatility.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);
        }

        List<BigDecimal> returns = dailyReturns(prices);
        BigDecimal avgReturn = movingAverage(returns);
        return avgReturn.subtract(RISK_FREE_RATE)
                .divide(volatility, 6, RoundingMode.HALF_UP);
    }

    private List<BigDecimal> dailyReturns(List<BigDecimal> prices) {
        List<BigDecimal> returns = new ArrayList<>();
        for (int i = 1; i < prices.size(); i++) {
            BigDecimal prev = prices.get(i - 1);
            BigDecimal curr = prices.get(i);
            if (prev.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            returns.add(curr.subtract(prev).divide(prev, 8, RoundingMode.HALF_UP));
        }

        if (returns.isEmpty()) {
            returns.add(BigDecimal.ZERO);
        }
        return returns;
    }
}
