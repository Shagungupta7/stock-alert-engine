package com.stockalert.alertservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Simulates fetching real-time stock prices.
 * In production, replace fetchPrice() with a call to a real API
 * such as Alpha Vantage, Yahoo Finance, or Finnhub.
 */
@Service
@Slf4j
public class StockPriceService {

    private final Random random = new Random();

    // Seed prices for common symbols — simulates realistic starting points
    private final Map<String, BigDecimal> basePrices = new HashMap<>() {{
        put("AAPL",  BigDecimal.valueOf(185.00));
        put("GOOGL", BigDecimal.valueOf(140.00));
        put("MSFT",  BigDecimal.valueOf(380.00));
        put("TSLA",  BigDecimal.valueOf(250.00));
        put("AMZN",  BigDecimal.valueOf(178.00));
        put("NVDA",  BigDecimal.valueOf(875.00));
        put("META",  BigDecimal.valueOf(500.00));
        put("NFLX",  BigDecimal.valueOf(620.00));
    }};

    /**
     * Returns a simulated current price for the given symbol.
     * Fluctuates ±3% randomly around the base price.
     */
    public BigDecimal fetchPrice(String symbol) {
        BigDecimal base = basePrices.getOrDefault(symbol.toUpperCase(), BigDecimal.valueOf(100.00));
        double fluctuation = 1 + (random.nextDouble() * 0.06 - 0.03); // ±3%
        BigDecimal price = base.multiply(BigDecimal.valueOf(fluctuation))
                               .setScale(2, RoundingMode.HALF_UP);
        log.debug("Fetched price for {}: {}", symbol, price);
        return price;
    }
}
