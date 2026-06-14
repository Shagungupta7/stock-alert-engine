package com.stockalert.alertservice.kafka;

import com.stockalert.alertservice.dto.AlertDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertEventProducer {

    private final KafkaTemplate<String, AlertDto.AlertTriggeredEvent> kafkaTemplate;

    @Value("${kafka.topics.alert-triggered}")
    private String alertTriggeredTopic;

    public void sendAlertTriggeredEvent(AlertDto.AlertTriggeredEvent event) {
        CompletableFuture<SendResult<String, AlertDto.AlertTriggeredEvent>> future =
                kafkaTemplate.send(alertTriggeredTopic, event.getStockSymbol(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Alert event sent for symbol: {} alertId: {}, offset: {}",
                        event.getStockSymbol(),
                        event.getAlertId(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to send alert event for alertId: {}", event.getAlertId(), ex);
            }
        });
    }
}
