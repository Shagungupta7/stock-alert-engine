package com.stockalert.notificationservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AlertTriggeredEvent {
    private Long alertId;
    private Long userId;
    private String userEmail;
    private String stockSymbol;
    private String alertType;
    private BigDecimal targetPrice;
    private BigDecimal currentPrice;
    private LocalDateTime triggeredAt;
}
