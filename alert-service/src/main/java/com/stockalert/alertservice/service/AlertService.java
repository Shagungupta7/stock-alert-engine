package com.stockalert.alertservice.service;

import com.stockalert.alertservice.dto.AlertDto;
import com.stockalert.alertservice.kafka.AlertEventProducer;
import com.stockalert.alertservice.model.Alert;
import com.stockalert.alertservice.repository.AlertRepository;
import com.stockalert.alertservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private final StockPriceService stockPriceService;
    private final AlertEventProducer alertEventProducer;

    public AlertDto.AlertResponse createAlert(AlertDto.CreateRequest request, AuthenticatedUser user) {
        Alert alert = Alert.builder()
                .userId(user.getUserId())
                .userEmail(user.getEmail())
                .stockSymbol(request.getStockSymbol().toUpperCase())
                .alertType(request.getAlertType())
                .targetPrice(request.getTargetPrice())
                .status(Alert.AlertStatus.ACTIVE)
                .build();

        return AlertDto.AlertResponse.from(alertRepository.save(alert));
    }

    public List<AlertDto.AlertResponse> getUserAlerts(Long userId) {
        return alertRepository.findByUserId(userId)
                .stream()
                .map(AlertDto.AlertResponse::from)
                .collect(Collectors.toList());
    }

    public AlertDto.AlertResponse getAlert(Long alertId, Long userId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found"));

        if (!alert.getUserId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        return AlertDto.AlertResponse.from(alert);
    }

    @Transactional
    public void cancelAlert(Long alertId, Long userId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found"));

        if (!alert.getUserId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        if (alert.getStatus() != Alert.AlertStatus.ACTIVE) {
            throw new IllegalStateException("Only active alerts can be cancelled");
        }

        alert.setStatus(Alert.AlertStatus.CANCELLED);
        alertRepository.save(alert);
    }

    /**
     * Runs every 30 seconds. Groups active alerts by symbol,
     * fetches one price per symbol, then checks all alerts for that symbol.
     */
    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void checkAlerts() {
        List<Alert> activeAlerts = alertRepository.findByStatus(Alert.AlertStatus.ACTIVE);

        if (activeAlerts.isEmpty()) {
            return;
        }

        // Group by symbol to minimise price-fetch calls
        Map<String, List<Alert>> bySymbol = activeAlerts.stream()
                .collect(Collectors.groupingBy(Alert::getStockSymbol));

        for (Map.Entry<String, List<Alert>> entry : bySymbol.entrySet()) {
            String symbol = entry.getKey();
            BigDecimal currentPrice = stockPriceService.fetchPrice(symbol);
            log.info("Checking {} alerts for {} at price {}", entry.getValue().size(), symbol, currentPrice);

            for (Alert alert : entry.getValue()) {
                if (shouldTrigger(alert, currentPrice)) {
                    triggerAlert(alert, currentPrice);
                }
            }
        }
    }

    private boolean shouldTrigger(Alert alert, BigDecimal currentPrice) {
        return switch (alert.getAlertType()) {
            case PRICE_ABOVE -> currentPrice.compareTo(alert.getTargetPrice()) >= 0;
            case PRICE_BELOW -> currentPrice.compareTo(alert.getTargetPrice()) <= 0;
        };
    }

    private void triggerAlert(Alert alert, BigDecimal currentPrice) {
        alert.setStatus(Alert.AlertStatus.TRIGGERED);
        alert.setTriggeredAt(LocalDateTime.now());
        alertRepository.save(alert);

        AlertDto.AlertTriggeredEvent event = new AlertDto.AlertTriggeredEvent();
        event.setAlertId(alert.getId());
        event.setUserId(alert.getUserId());
        event.setUserEmail(alert.getUserEmail());
        event.setStockSymbol(alert.getStockSymbol());
        event.setAlertType(alert.getAlertType());
        event.setTargetPrice(alert.getTargetPrice());
        event.setCurrentPrice(currentPrice);
        event.setTriggeredAt(alert.getTriggeredAt());

        alertEventProducer.sendAlertTriggeredEvent(event);
        log.info("Alert {} triggered for {} — {} hit {}", alert.getId(), alert.getUserEmail(), alert.getStockSymbol(), currentPrice);
    }
}
