package com.tradingsim.platform.marketdata.service;

import com.tradingsim.platform.marketdata.dto.PriceQuoteResponse;
import com.tradingsim.platform.marketdata.dto.PricePointResponse;
import com.tradingsim.platform.marketdata.dto.StockDetailResponse;

import java.math.BigDecimal;
import java.util.List;

public interface MarketDataService {
    BigDecimal getLatestPrice(String symbol);
    PriceQuoteResponse getPriceQuote(String symbol);
    List<BigDecimal> getHistoricalClosePrices(String symbol);
    List<PricePointResponse> getPriceSeries(String symbol);
    StockDetailResponse getStockDetails(String symbol);
}
