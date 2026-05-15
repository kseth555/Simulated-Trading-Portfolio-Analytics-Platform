package com.tradingsim.platform.aiask.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradingsim.platform.aggregation.dto.DecisionSupportResponse;
import com.tradingsim.platform.aggregation.service.DecisionSupportService;
import com.tradingsim.platform.aiask.dto.AiAskRequest;
import com.tradingsim.platform.aiask.dto.AiAskResponse;
import com.tradingsim.platform.aiask.service.AiAskService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class AiAskServiceImpl implements AiAskService {

    private final DecisionSupportService decisionSupportService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.ai.openai-api-key:}")
    private String openAiApiKey;

    @Value("${app.ai.openai-model:gpt-4o-mini}")
    private String openAiModel;

    public AiAskServiceImpl(DecisionSupportService decisionSupportService,
                            RestTemplate restTemplate,
                            ObjectMapper objectMapper) {
        this.decisionSupportService = decisionSupportService;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiAskResponse ask(Long userId, AiAskRequest request) {
        DecisionSupportResponse support = decisionSupportService
                .getDecisionSupport(userId, request.portfolioId(), request.symbol());

        String context = "Risk=" + support.strategy().riskLevel()
                + ", Suggestion=" + support.strategy().suggestion()
                + ", PortfolioValue=" + support.portfolio().totalValue()
                + ", TotalPnL=" + support.portfolio().totalPnl()
                + ", TopNews=" + support.newsAi().headlines().stream().findFirst().orElse("N/A");

        if (openAiApiKey == null || openAiApiKey.isBlank()) {
            String answer = "AI key not configured. Rule-based guidance: " + support.strategy().suggestion()
                    + ". Current risk is " + support.strategy().riskLevel()
                    + ". Consider reducing concentration and improving diversification while monitoring sentiment.";
            return new AiAskResponse(answer, "RULE_ENGINE");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(openAiApiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = Map.of(
                    "model", openAiModel,
                    "messages", List.of(
                            Map.of("role", "system", "content", "You are a financial assistant. Be concise and practical."),
                            Map.of("role", "user", "content", "Question: " + request.question() + "\nContext: " + context)
                    )
            );

            ResponseEntity<String> response = restTemplate.exchange(
                    "https://api.openai.com/v1/chat/completions",
                    org.springframework.http.HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            String content = root.path("choices").get(0).path("message").path("content").asText();
            return new AiAskResponse(content, "OPENAI");
        } catch (Exception ex) {
            String fallback = "AI request failed. Rule-based guidance: " + support.strategy().suggestion();
            return new AiAskResponse(fallback, "RULE_ENGINE_FALLBACK");
        }
    }
}
