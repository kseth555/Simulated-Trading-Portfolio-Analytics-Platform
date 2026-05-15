package com.tradingsim.platform.strategy.service;

import com.tradingsim.platform.strategy.dto.StrategySignalResponse;

public interface StrategyService {
    StrategySignalResponse evaluate(Long userId, Long portfolioId, String symbol);
}
