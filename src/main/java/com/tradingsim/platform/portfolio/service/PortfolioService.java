package com.tradingsim.platform.portfolio.service;

import com.tradingsim.platform.portfolio.dto.PortfolioSummaryResponse;
import com.tradingsim.platform.portfolio.dto.TradeRequest;
import com.tradingsim.platform.portfolio.dto.TradeResponse;

public interface PortfolioService {
    TradeResponse buy(Long userId, TradeRequest request);
    TradeResponse sell(Long userId, TradeRequest request);
    PortfolioSummaryResponse getSummary(Long userId, Long portfolioId);
}
