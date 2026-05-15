package com.tradingsim.platform.newsai.service.impl;

import com.tradingsim.platform.newsai.client.GoogleNewsRssClient;
import com.tradingsim.platform.newsai.dto.NewsInsightResponse;
import com.tradingsim.platform.newsai.service.NewsAiService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NewsAiServiceImpl implements NewsAiService {

    private final GoogleNewsRssClient googleNewsRssClient;

    public NewsAiServiceImpl(GoogleNewsRssClient googleNewsRssClient) {
        this.googleNewsRssClient = googleNewsRssClient;
    }

    @Override
    @Cacheable(cacheNames = "newsInsights", key = "#symbol.toUpperCase()")
    public NewsInsightResponse getInsights(String symbol) {
        String normalized = symbol.toUpperCase();

        List<String> headlines = googleNewsRssClient.fetchHeadlines(normalized);
        if (headlines.isEmpty()) {
            headlines = List.of("No recent headlines available for " + normalized);
        }

        Map<String, String> sectorSignals = new LinkedHashMap<>();
        sectorSignals.put("MACRO", "neutral");
        sectorSignals.put("ENERGY", "elevated risk");
        sectorSignals.put("EQUITY", "mixed sentiment");

        String interpretation = "Macro and sector signals indicate elevated near-term volatility. "
                + "Maintain position discipline, prefer gradual entries, and validate concentration risk "
                + "before increasing exposure in " + normalized + ".";

        return new NewsInsightResponse(normalized, headlines, sectorSignals, interpretation);
    }
}
