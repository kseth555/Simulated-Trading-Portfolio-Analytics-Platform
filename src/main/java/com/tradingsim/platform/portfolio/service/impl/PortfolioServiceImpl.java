package com.tradingsim.platform.portfolio.service.impl;

import com.tradingsim.platform.common.enums.TransactionType;
import com.tradingsim.platform.common.exception.ApiException;
import com.tradingsim.platform.account.entity.UserProfile;
import com.tradingsim.platform.account.repository.UserProfileRepository;
import com.tradingsim.platform.portfolio.dto.HoldingResponse;
import com.tradingsim.platform.portfolio.dto.PortfolioSummaryResponse;
import com.tradingsim.platform.portfolio.dto.TradeRequest;
import com.tradingsim.platform.portfolio.dto.TradeResponse;
import com.tradingsim.platform.portfolio.entity.Portfolio;
import com.tradingsim.platform.portfolio.entity.Transaction;
import com.tradingsim.platform.portfolio.repository.PortfolioRepository;
import com.tradingsim.platform.portfolio.repository.TransactionRepository;
import com.tradingsim.platform.portfolio.service.PortfolioService;
import com.tradingsim.platform.marketdata.service.MarketDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PortfolioServiceImpl implements PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final TransactionRepository transactionRepository;
    private final UserProfileRepository userProfileRepository;
    private final MarketDataService marketDataService;

    public PortfolioServiceImpl(PortfolioRepository portfolioRepository,
                                TransactionRepository transactionRepository,
                                UserProfileRepository userProfileRepository,
                                MarketDataService marketDataService) {
        this.portfolioRepository = portfolioRepository;
        this.transactionRepository = transactionRepository;
        this.userProfileRepository = userProfileRepository;
        this.marketDataService = marketDataService;
    }

    @Override
    @Transactional
    public TradeResponse buy(Long userId, TradeRequest request) {
        Portfolio portfolio = getOwnedPortfolio(userId, request.portfolioId());
        return executeTrade(portfolio, request, TransactionType.BUY);
    }

    @Override
    @Transactional
    public TradeResponse sell(Long userId, TradeRequest request) {
        Portfolio portfolio = getOwnedPortfolio(userId, request.portfolioId());

        String symbol = request.symbol().toUpperCase();
        BigDecimal currentQuantity = calculateCurrentQuantity(portfolio.getId(), symbol);
        if (currentQuantity.compareTo(request.quantity()) < 0) {
            throw new ApiException("Insufficient holdings for symbol: " + symbol);
        }

        return executeTrade(portfolio, request, TransactionType.SELL);
    }

    @Override
    @Transactional(readOnly = true)
    public PortfolioSummaryResponse getSummary(Long userId, Long portfolioId) {
        Portfolio portfolio = getOwnedPortfolio(userId, portfolioId);
        List<Transaction> transactions = transactionRepository.findByPortfolioIdOrderByExecutedAtAsc(portfolio.getId());

        Map<String, PositionAccumulator> positions = new HashMap<>();
        for (Transaction tx : transactions) {
            String symbol = tx.getSymbol().toUpperCase();
            positions.putIfAbsent(symbol, new PositionAccumulator());
            positions.get(symbol).apply(tx);
        }

        List<HoldingResponse> holdings = new ArrayList<>();
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (Map.Entry<String, PositionAccumulator> entry : positions.entrySet()) {
            String symbol = entry.getKey();
            PositionAccumulator pos = entry.getValue();
            if (pos.quantity.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal avgPrice = pos.totalCost.divide(pos.quantity, 4, RoundingMode.HALF_UP);
            BigDecimal currentPrice = marketDataService.getLatestPrice(symbol);
            BigDecimal marketValue = currentPrice.multiply(pos.quantity).setScale(4, RoundingMode.HALF_UP);
            BigDecimal cost = avgPrice.multiply(pos.quantity).setScale(4, RoundingMode.HALF_UP);
            BigDecimal pnl = marketValue.subtract(cost).setScale(4, RoundingMode.HALF_UP);

            holdings.add(new HoldingResponse(symbol, pos.quantity, avgPrice, currentPrice, marketValue, pnl));
            totalValue = totalValue.add(marketValue);
            totalCost = totalCost.add(cost);
        }

        return new PortfolioSummaryResponse(
                portfolio.getId(),
                totalValue.setScale(4, RoundingMode.HALF_UP),
                totalCost.setScale(4, RoundingMode.HALF_UP),
                totalValue.subtract(totalCost).setScale(4, RoundingMode.HALF_UP),
                holdings
        );
    }

    private TradeResponse executeTrade(Portfolio portfolio, TradeRequest request, TransactionType type) {
        String symbol = request.symbol().toUpperCase();
        BigDecimal latestPrice = marketDataService.getLatestPrice(symbol);
        BigDecimal totalAmount = latestPrice.multiply(request.quantity()).setScale(4, RoundingMode.HALF_UP);

        UserProfile profile = userProfileRepository.findByUserId(portfolio.getUser().getId())
                .orElseThrow(() -> new ApiException("User profile not found"));

        if (type == TransactionType.BUY) {
            if (profile.getVirtualBalance().compareTo(totalAmount) < 0) {
                throw new ApiException("Insufficient virtual balance");
            }
            profile.setVirtualBalance(profile.getVirtualBalance().subtract(totalAmount).setScale(4, RoundingMode.HALF_UP));
        } else {
            profile.setVirtualBalance(profile.getVirtualBalance().add(totalAmount).setScale(4, RoundingMode.HALF_UP));
        }
        userProfileRepository.save(profile);

        Transaction tx = new Transaction();
        tx.setPortfolio(portfolio);
        tx.setSymbol(symbol);
        tx.setQuantity(request.quantity());
        tx.setExecutedPrice(latestPrice);
        tx.setTotalAmount(totalAmount);
        tx.setType(type);

        tx = transactionRepository.save(tx);

        return new TradeResponse(
                tx.getId(),
                portfolio.getId(),
                tx.getSymbol(),
                tx.getQuantity(),
                tx.getExecutedPrice(),
                tx.getTotalAmount(),
                tx.getType(),
                tx.getExecutedAt()
        );
    }

    private Portfolio getOwnedPortfolio(Long userId, Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ApiException("Portfolio not found"));

        if (!portfolio.getUser().getId().equals(userId)) {
            throw new ApiException("Access denied for portfolio");
        }
        return portfolio;
    }

    private BigDecimal calculateCurrentQuantity(Long portfolioId, String symbol) {
        List<Transaction> transactions = transactionRepository.findByPortfolioIdOrderByExecutedAtAsc(portfolioId);
        BigDecimal quantity = BigDecimal.ZERO;
        for (Transaction tx : transactions) {
            if (!symbol.equalsIgnoreCase(tx.getSymbol())) {
                continue;
            }
            if (tx.getType() == TransactionType.BUY) {
                quantity = quantity.add(tx.getQuantity());
            } else {
                quantity = quantity.subtract(tx.getQuantity());
            }
        }
        return quantity;
    }

    private static class PositionAccumulator {
        private BigDecimal quantity = BigDecimal.ZERO;
        private BigDecimal totalCost = BigDecimal.ZERO;

        private void apply(Transaction tx) {
            if (tx.getType() == TransactionType.BUY) {
                quantity = quantity.add(tx.getQuantity());
                totalCost = totalCost.add(tx.getExecutedPrice().multiply(tx.getQuantity()));
                return;
            }

            if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
                return;
            }

            BigDecimal avg = totalCost.divide(quantity, 8, RoundingMode.HALF_UP);
            quantity = quantity.subtract(tx.getQuantity());
            totalCost = totalCost.subtract(avg.multiply(tx.getQuantity()));

            if (quantity.compareTo(BigDecimal.ZERO) < 0) {
                quantity = BigDecimal.ZERO;
                totalCost = BigDecimal.ZERO;
            }
        }
    }
}
