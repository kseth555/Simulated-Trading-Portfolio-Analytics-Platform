package com.tradingsim.platform.marketdata.controller;

import com.tradingsim.platform.marketdata.dto.PriceQuoteResponse;
import com.tradingsim.platform.marketdata.dto.PricePointResponse;
import com.tradingsim.platform.marketdata.dto.StockDetailResponse;
import com.tradingsim.platform.marketdata.service.MarketDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/market-data")
public class MarketDataController {

    private final MarketDataService marketDataService;

    public MarketDataController(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @GetMapping("/price")
    public PriceQuoteResponse getLatestPrice(@RequestParam String symbol) {
        return marketDataService.getPriceQuote(symbol);
    }

    @GetMapping("/history")
    public List<PricePointResponse> getPriceHistory(@RequestParam String symbol) {
        return marketDataService.getPriceSeries(symbol);
    }

    @GetMapping("/details")
    public StockDetailResponse getStockDetails(@RequestParam String symbol) {
        return marketDataService.getStockDetails(symbol);
    }
}
