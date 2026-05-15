package com.tradingsim.platform.newsai.service;

import com.tradingsim.platform.newsai.dto.NewsInsightResponse;

public interface NewsAiService {
    NewsInsightResponse getInsights(String symbol);
}
