package com.tradingsim.platform.analytics.service;

import com.tradingsim.platform.analytics.dto.AnalyticsReportResponse;

public interface AnalyticsService {
    AnalyticsReportResponse analyzeSymbol(String symbol);
}
