package com.tradingsim.platform.aggregation.controller;

import com.tradingsim.platform.aggregation.dto.DecisionSupportResponse;
import com.tradingsim.platform.aggregation.service.DecisionSupportService;
import com.tradingsim.platform.common.util.SecurityUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/decision-support")
public class DecisionSupportController {

    private final DecisionSupportService decisionSupportService;

    public DecisionSupportController(DecisionSupportService decisionSupportService) {
        this.decisionSupportService = decisionSupportService;
    }

    @GetMapping("/{portfolioId}")
    public DecisionSupportResponse decisionSupport(@PathVariable Long portfolioId, @RequestParam String symbol) {
        return decisionSupportService.getDecisionSupport(SecurityUtils.currentUserId(), portfolioId, symbol);
    }
}
