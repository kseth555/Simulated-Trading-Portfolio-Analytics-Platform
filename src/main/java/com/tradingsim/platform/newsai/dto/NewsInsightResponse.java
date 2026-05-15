package com.tradingsim.platform.newsai.dto;

import java.util.List;
import java.util.Map;

public record NewsInsightResponse(
        String symbol,
        List<String> headlines,
        Map<String, String> sectorSignals,
        String aiInterpretation
) {
}
