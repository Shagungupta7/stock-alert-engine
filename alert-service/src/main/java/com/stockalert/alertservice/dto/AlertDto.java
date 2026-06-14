package com.stockalert.alertservice.dto;

import com.stockalert.alertservice.model.Alert;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AlertDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "Stock symbol is required")
        private String stockSymbol;

        @NotNull(message = "Alert type is required")
        private Alert.AlertType alertType;

        @NotNull(message = "Target price is required")
        @DecimalMin(value = "0.01", message = "Target price must be positive")
        private BigDecimal targetPrice;
    }

    @Data
    public static class AlertResponse {
        private Long id;
        private Long userId;
        private String stockSymbol;
        private Alert.AlertType alertType;
        private BigDecimal targetPrice;
        private Alert.AlertStatus status;
        private LocalDateTime triggeredAt;
        private LocalDateTime createdAt;

        public static AlertResponse from(Alert alert) {
            AlertResponse res = new AlertResponse();
            res.id = alert.getId();
            res.userId = alert.getUserId();
            res.stockSymbol = alert.getStockSymbol();
            res.alertType = alert.getAlertType();
            res.targetPrice = alert.getTargetPrice();
            res.status = alert.getStatus();
            res.triggeredAt = alert.getTriggeredAt();
            res.createdAt = alert.getCreatedAt();
            return res;
        }
    }

    @Data
    public static class AlertTriggeredEvent {
        private Long alertId;
        private Long userId;
        private String userEmail;
        private String stockSymbol;
        private Alert.AlertType alertType;
        private BigDecimal targetPrice;
        private BigDecimal currentPrice;
        private LocalDateTime triggeredAt;
    }
}
