package com.tradingsim.platform.newsai.controller;

import com.tradingsim.platform.newsai.dto.NewsInsightResponse;
import com.tradingsim.platform.newsai.service.NewsAiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/news-ai")
public class NewsAiController {

    private final NewsAiService newsAiService;

    public NewsAiController(NewsAiService newsAiService) {
        this.newsAiService = newsAiService;
    }

    @GetMapping("/insights")
    public NewsInsightResponse insights(@RequestParam String symbol) {
        return newsAiService.getInsights(symbol);
    }
}
