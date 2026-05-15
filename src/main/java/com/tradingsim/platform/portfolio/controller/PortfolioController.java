package com.tradingsim.platform.portfolio.controller;

import com.tradingsim.platform.common.util.SecurityUtils;
import com.tradingsim.platform.portfolio.dto.PortfolioSummaryResponse;
import com.tradingsim.platform.portfolio.dto.TradeRequest;
import com.tradingsim.platform.portfolio.dto.TradeResponse;
import com.tradingsim.platform.portfolio.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping("/buy")
    public TradeResponse buy(@Valid @RequestBody TradeRequest request) {
        return portfolioService.buy(SecurityUtils.currentUserId(), request);
    }

    @PostMapping("/sell")
    public TradeResponse sell(@Valid @RequestBody TradeRequest request) {
        return portfolioService.sell(SecurityUtils.currentUserId(), request);
    }

    @GetMapping("/{portfolioId}/summary")
    public PortfolioSummaryResponse summary(@PathVariable Long portfolioId) {
        return portfolioService.getSummary(SecurityUtils.currentUserId(), portfolioId);
    }
}
