package com.tradingsim.platform.analytics.controller;

import com.tradingsim.platform.analytics.dto.AnalyticsReportResponse;
import com.tradingsim.platform.analytics.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/{symbol}")
    public AnalyticsReportResponse analyze(@PathVariable String symbol) {
        return analyticsService.analyzeSymbol(symbol);
    }
}
