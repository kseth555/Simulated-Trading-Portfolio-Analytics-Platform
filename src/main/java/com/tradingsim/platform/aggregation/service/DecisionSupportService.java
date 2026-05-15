package com.tradingsim.platform.aggregation.service;

import com.tradingsim.platform.aggregation.dto.DecisionSupportResponse;

public interface DecisionSupportService {
    DecisionSupportResponse getDecisionSupport(Long userId, Long portfolioId, String symbol);
}
