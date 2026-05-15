package com.tradingsim.platform.strategy.controller;

import com.tradingsim.platform.common.util.SecurityUtils;
import com.tradingsim.platform.strategy.dto.StrategySignalResponse;
import com.tradingsim.platform.strategy.service.StrategyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/strategy")
public class StrategyController {

    private final StrategyService strategyService;

    public StrategyController(StrategyService strategyService) {
        this.strategyService = strategyService;
    }

    @GetMapping("/{portfolioId}/evaluate")
    public StrategySignalResponse evaluate(@PathVariable Long portfolioId, @RequestParam String symbol) {
        return strategyService.evaluate(SecurityUtils.currentUserId(), portfolioId, symbol);
    }
}
