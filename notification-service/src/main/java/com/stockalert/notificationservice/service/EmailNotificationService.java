package com.stockalert.notificationservice.service;

import com.stockalert.notificationservice.dto.AlertTriggeredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    public void sendAlertEmail(AlertTriggeredEvent event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(event.getUserEmail());
            message.setSubject(buildSubject(event));
            message.setText(buildBody(event));

            mailSender.send(message);
            log.info("Email sent to {} for alert {} on {}", event.getUserEmail(), event.getAlertId(), event.getStockSymbol());
        } catch (Exception e) {
            log.error("Failed to send email for alert {}", event.getAlertId(), e);
        }
    }

    private String buildSubject(AlertTriggeredEvent event) {
        String direction = "PRICE_ABOVE".equals(event.getAlertType()) ? "above" : "below";
        return String.format("🔔 Stock Alert: %s is %s $%s",
                event.getStockSymbol(), direction, event.getTargetPrice());
    }

    private String buildBody(AlertTriggeredEvent event) {
        String direction = "PRICE_ABOVE".equals(event.getAlertType()) ? "above" : "below";
        return String.format("""
                Hello,

                Your stock alert has been triggered!

                Stock Symbol : %s
                Alert Type   : Price %s target
                Target Price : $%s
                Current Price: $%s
                Triggered At : %s

                You can log in to manage your alerts.

                — Stock Alert Engine
                """,
                event.getStockSymbol(),
                direction,
                event.getTargetPrice(),
                event.getCurrentPrice(),
                event.getTriggeredAt()
        );
    }
}
