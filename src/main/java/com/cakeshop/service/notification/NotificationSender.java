package com.cakeshop.service.notification;

import com.cakeshop.service.notification.model.NotificationMessage;

/**
 * Interface to decouple the external notification library from business logic.
 */
public interface NotificationSender {
    void send(String email, String phoneNumber, NotificationMessage message);
}