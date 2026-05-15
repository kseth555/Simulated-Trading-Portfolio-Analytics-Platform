package com.tradingsim.platform.marketdata.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradingsim.platform.common.exception.ApiException;
import com.tradingsim.platform.marketdata.dto.PricePointResponse;
import com.tradingsim.platform.marketdata.dto.PriceQuoteResponse;
import com.tradingsim.platform.marketdata.dto.StockDetailResponse;
import com.tradingsim.platform.marketdata.service.MarketDataService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MarketDataServiceImpl implements MarketDataService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final long cacheTtlSeconds;
    private final String preferredProvider;
    private final String upstoxBaseUrl;
    private final String upstoxApiKey;
    private final String upstoxAccessToken;

    private final Set<String> hotSymbols = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String, CacheEntry> priceCache = new ConcurrentHashMap<>();

    public MarketDataServiceImpl(RestTemplate restTemplate,
                                 ObjectMapper objectMapper,
                                 @Value("${app.market-data.cache-ttl-seconds}") long cacheTtlSeconds,
                                 @Value("${app.market-data.preferred-provider:yahoo}") String preferredProvider,
                                 @Value("${app.market-data.upstox-base-url:https://api.upstox.com/v2}") String upstoxBaseUrl,
                                 @Value("${app.market-data.upstox-api-key:}") String upstoxApiKey,
                                 @Value("${app.market-data.upstox-access-token:}") String upstoxAccessToken) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.cacheTtlSeconds = cacheTtlSeconds;
        this.preferredProvider = preferredProvider;
        this.upstoxBaseUrl = upstoxBaseUrl;
        this.upstoxApiKey = upstoxApiKey;
        this.upstoxAccessToken = upstoxAccessToken;
    }

    @Override
    public BigDecimal getLatestPrice(String symbol) {
        String normalized = symbol.toUpperCase();
        hotSymbols.add(normalized);

        CacheEntry cached = priceCache.get(normalized);
        if (cached != null && !cached.isStale(cacheTtlSeconds)) {
            return cached.price();
        }

        BigDecimal latest = fetchLatestPriceFromYahoo(normalized);
        priceCache.put(normalized, new CacheEntry(latest, Instant.now()));
        return latest;
    }

    @Override
    public PriceQuoteResponse getPriceQuote(String symbol) {
        String normalized = symbol.toUpperCase();
        return new PriceQuoteResponse(normalized, getLatestPrice(normalized), Instant.now());
    }

    @Override
    public List<PricePointResponse> getPriceSeries(String symbol) {
        List<BigDecimal> closes = getHistoricalClosePrices(symbol);
        List<PricePointResponse> points = new ArrayList<>();
        for (int i = 0; i < closes.size(); i++) {
            points.add(new PricePointResponse(i + 1, closes.get(i)));
        }
        return points;
    }

    @Override
    public StockDetailResponse getStockDetails(String symbol) {
        String normalized = symbol.toUpperCase();
        String url = "https://query1.finance.yahoo.com/v7/finance/quote?symbols=" + normalized;
        try {
            String payload = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(payload);
            JsonNode result = root.path("quoteResponse").path("result");
            if (!result.isArray() || result.isEmpty()) {
                throw new ApiException("Symbol not found: " + normalized);
            }

            JsonNode quote = result.get(0);
            return new StockDetailResponse(
                    normalized,
                    quote.path("longName").asText(quote.path("shortName").asText(normalized)),
                    quote.path("fullExchangeName").asText("Unknown"),
                    quote.path("currency").asText("USD"),
                    quote.path("regularMarketPrice").decimalValue(),
                    quote.path("regularMarketPreviousClose").decimalValue(),
                    quote.path("regularMarketDayHigh").decimalValue(),
                    quote.path("regularMarketDayLow").decimalValue(),
                    "YAHOO",
                    Instant.now()
            );
        } catch (Exception ex) {
            BigDecimal fallbackPrice = getLatestPrice(normalized);
            return new StockDetailResponse(
                    normalized,
                    normalized,
                    "Unknown",
                    "USD",
                    fallbackPrice,
                    fallbackPrice,
                    fallbackPrice,
                    fallbackPrice,
                    "FALLBACK",
                    Instant.now()
            );
        }
    }

    @Override
    @Cacheable(cacheNames = "historicalPrices", key = "#symbol.toUpperCase()")
    public List<BigDecimal> getHistoricalClosePrices(String symbol) {
        String normalized = symbol.toUpperCase();
        String url = "https://query1.finance.yahoo.com/v8/finance/chart/" + normalized + "?range=1mo&interval=1d";

        try {
            String payload = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(payload);
            JsonNode close = root.path("chart").path("result").get(0)
                    .path("indicators").path("quote").get(0)
                    .path("close");

            List<BigDecimal> prices = new ArrayList<>();
            if (close.isArray()) {
                for (JsonNode node : close) {
                    if (!node.isNull()) {
                        prices.add(node.decimalValue());
                    }
                }
            }

            if (prices.isEmpty()) {
                throw new ApiException("No historical data for symbol: " + normalized);
            }
            return prices;
        } catch (Exception e) {
            List<BigDecimal> fallback = fetchHistoricalPricesFromStooq(normalized);
            if (!fallback.isEmpty()) {
                return fallback;
            }
            throw new ApiException("Failed to fetch historical prices for symbol: " + normalized);
        }
    }

    @Async
    @Scheduled(fixedDelayString = "${app.market-data.cache-ttl-seconds}000")
    public void refreshHotSymbols() {
        for (String symbol : hotSymbols) {
            try {
                BigDecimal latest = fetchLatestPriceFromYahoo(symbol);
                priceCache.put(symbol, new CacheEntry(latest, Instant.now()));
            } catch (Exception ignored) {
            }
        }
    }

    private BigDecimal fetchLatestPriceFromYahoo(String symbol) {
        if ("upstox".equalsIgnoreCase(preferredProvider)) {
            BigDecimal upstoxPrice = fetchLatestPriceFromUpstox(symbol);
            if (upstoxPrice != null) {
                return upstoxPrice;
            }
        }

        String url = "https://query1.finance.yahoo.com/v7/finance/quote?symbols=" + symbol;
        try {
            String payload = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(payload);
            JsonNode result = root.path("quoteResponse").path("result");
            if (!result.isArray() || result.isEmpty()) {
                throw new ApiException("Symbol not found: " + symbol);
            }

            JsonNode quoteNode = result.get(0);
            JsonNode marketPrice = quoteNode.path("regularMarketPrice");
            if (marketPrice.isMissingNode() || marketPrice.isNull()) {
                throw new ApiException("Price unavailable for symbol: " + symbol);
            }
            return marketPrice.decimalValue();
        } catch (ApiException ex) {
            BigDecimal fallback = fetchLatestPriceFromStooq(symbol);
            if (fallback != null) {
                return fallback;
            }
            throw ex;
        } catch (Exception e) {
            BigDecimal fallback = fetchLatestPriceFromStooq(symbol);
            if (fallback != null) {
                return fallback;
            }
            throw new ApiException("Failed to fetch latest price for symbol: " + symbol);
        }
    }

    private BigDecimal fetchLatestPriceFromUpstox(String symbol) {
        if (upstoxAccessToken == null || upstoxAccessToken.isBlank()) {
            return null;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(upstoxAccessToken);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            if (upstoxApiKey != null && !upstoxApiKey.isBlank()) {
                headers.set("Api-Version", "2.0");
            }

            String instrument = symbol.contains("|") ? symbol : "NSE_EQ|" + symbol;
            String url = upstoxBaseUrl + "/market-quote/quotes?symbol=" + instrument;
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode data = root.path("data");
            JsonNode first = data.elements().hasNext() ? data.elements().next() : null;
            if (first == null || first.path("last_price").isMissingNode()) {
                return null;
            }
            return first.path("last_price").decimalValue();
        } catch (Exception ignored) {
            return null;
        }
    }

    private BigDecimal fetchLatestPriceFromStooq(String symbol) {
        try {
            String stooqSymbol = toStooqSymbol(symbol);
            String url = "https://stooq.com/q/l/?s=" + stooqSymbol + "&f=sd2t2ohlcv&h&e=csv";
            String csv = restTemplate.getForObject(url, String.class);
            if (csv == null || csv.isBlank()) {
                return null;
            }

            String[] lines = csv.split("\\r?\\n");
            if (lines.length < 2) {
                return null;
            }

            String[] values = lines[1].split(",");
            if (values.length < 7 || "N/D".equalsIgnoreCase(values[6])) {
                return null;
            }
            return new BigDecimal(values[6]);
        } catch (Exception ignored) {
            return null;
        }
    }

    private List<BigDecimal> fetchHistoricalPricesFromStooq(String symbol) {
        try {
            String stooqSymbol = toStooqSymbol(symbol);
            String url = "https://stooq.com/q/d/l/?s=" + stooqSymbol + "&i=d";
            String csv = restTemplate.getForObject(url, String.class);
            if (csv == null || csv.isBlank()) {
                return List.of();
            }

            List<BigDecimal> prices = new ArrayList<>();
            String[] lines = csv.split("\\r?\\n");
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] values = line.split(",");
                if (values.length < 5 || "N/D".equalsIgnoreCase(values[4])) {
                    continue;
                }
                prices.add(new BigDecimal(values[4]));
            }
            return prices;
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private String toStooqSymbol(String symbol) {
        String normalized = symbol.toLowerCase();
        if (normalized.contains(".")) {
            return normalized;
        }

        if (Arrays.asList("nifty", "sensex").contains(normalized)) {
            return normalized;
        }

        return normalized + ".us";
    }

    private record CacheEntry(BigDecimal price, Instant fetchedAt) {
        private boolean isStale(long ttlSeconds) {
            return fetchedAt.plusSeconds(ttlSeconds).isBefore(Instant.now());
        }
    }
}
