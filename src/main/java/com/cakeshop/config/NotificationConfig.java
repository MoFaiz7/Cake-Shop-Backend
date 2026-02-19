package com.cakeshop.config;

import com.cakeshop.service.notification.NotificationSender;
import com.cakeshop.service.notification.impl.NotificationApiSender;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class NotificationConfig {

    @Value("${notification.client.id}")
    private String clientId;

    @Value("${notification.client.secret}")
    private String clientSecret;

    @PostConstruct
    public void logConfig() {
        log.info("--- Initializing Notification Service ---");

        if (clientId == null || clientId.isEmpty() || clientId.contains("$")) {
            log.warn("Notification Client ID is missing or failed to resolve. Notifications may not work.");
        } else {
            String maskedId = clientId.length() > 4 ? clientId.substring(0, 4) + "***" : "***";
            log.info("Notification Client ID loaded successfully: {}", maskedId);
        }

        if (clientSecret == null || clientSecret.isEmpty()) {
            log.warn("Notification Client Secret is missing. Notifications may not work.");
        } else {
            log.info("Notification Client Secret loaded successfully.");
        }
    }

    @Bean
    public NotificationSender notificationSender() {
        return new NotificationApiSender(clientId, clientSecret);
    }
}
