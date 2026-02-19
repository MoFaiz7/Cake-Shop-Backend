package com.cakeshop.service.notification.impl;

import com.cakeshop.service.notification.NotificationSender;
import com.cakeshop.service.notification.model.NotificationMessage;
import com.notificationapi.NotificationApi;
import com.notificationapi.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;

@Slf4j
public class NotificationApiSender implements NotificationSender {

    private final NotificationApi api;

    public NotificationApiSender(String clientId, String clientSecret) {
        this.api = new NotificationApi(clientId, clientSecret);
    }

    @Override
    @Async
    public void send(String email, String phoneNumber, NotificationMessage message) {
        try {
            // Ensure phone number has country code or fallback
            String validPhone = (phoneNumber != null && !phoneNumber.isBlank()) ? phoneNumber : "+15550000000";

            User user = new User(email)
                    .setEmail(email)
                    .setNumber(validPhone);

            EmailOptions emailOptions = new EmailOptions()
                    .setSubject(message.emailSubject())
                    .setHtml(message.emailHtmlBody());

            SmsOptions smsOptions = new SmsOptions()
                    .setMessage(message.smsMessage());

            NotificationRequest request = new NotificationRequest(message.templateId(), user)
                    .setEmail(emailOptions)
                    .setSms(smsOptions);

            log.info("Sending notification [{}] to {}", message.templateId(), email);
            api.send(request);

        } catch (Exception e) {
            log.error("Failed to send notification to {}: {}", email, e.getMessage());
        }
    }
}