package com.stockalert.notificationservice.consumer;

import com.stockalert.notificationservice.dto.AlertTriggeredEvent;
import com.stockalert.notificationservice.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertEventConsumer {

    private final EmailNotificationService emailNotificationService;

    @KafkaListener(
            topics = "${kafka.topics.alert-triggered}",
            groupId = "notification-group"
    )
    public void consumeAlertTriggeredEvent(
            @Payload AlertTriggeredEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received alert event — alertId: {}, symbol: {}, partition: {}, offset: {}",
                event.getAlertId(), event.getStockSymbol(), partition, offset);

        emailNotificationService.sendAlertEmail(event);
    }
}
