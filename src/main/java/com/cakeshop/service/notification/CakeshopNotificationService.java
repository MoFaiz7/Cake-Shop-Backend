package com.cakeshop.service.notification;

import com.cakeshop.entity.Order;
import com.cakeshop.entity.User;
import com.cakeshop.service.notification.model.NotificationMessage;
import com.cakeshop.service.notification.template.EmailTemplateEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * High-level service handling business events for Cake Shop.
 */
@Service
@RequiredArgsConstructor
public class CakeshopNotificationService {

        private final NotificationSender notificationSender;
        private final EmailTemplateEngine templateEngine;

        private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");

        // --- Assets ---
        private static final String ICON_CAKE = "\uD83C\uDF82"; // 🎂
        private static final String ICON_CHECK = "\u2705"; // ✅
        private static final String ICON_CROSS = "\u274C"; // ❌
        private static final String ICON_TRUCK = "\uD83D\uDE9A"; // 🚚

        private static final String COLOR_PINK = "#EC4899";
        private static final String COLOR_SUCCESS = "#10B981";
        private static final String COLOR_DANGER = "#EF4444";
        private static final String COLOR_DARK = "#1F2937";

        public void sendOtp(User user, String otp) {
                String emailHtml = templateEngine.buildProfessionalEmail(
                                ICON_CAKE, COLOR_PINK,
                                "Verify Account",
                                "Use the code below to verify your identity.",
                                user.getFirstName(),
                                "OTP-SECURE",
                                new String[][] { { "OTP Code", otp }, { "Validity", "10 Minutes" } },
                                "Security Alert", "Do not share this code with anyone.");

                String sms = String.format("%s Your CakeShop OTP is %s. Valid for 10 mins.", ICON_CAKE, otp);

                notificationSender.send(user.getEmail(), user.getPhone(),
                                new NotificationMessage("auth_otp", "Verify Your Account - Cake Shop", emailHtml, sms));
        }

        public void sendOrderConfirmation(Order order) {
                String emailHtml = templateEngine.buildProfessionalEmail(
                                ICON_CHECK, COLOR_SUCCESS,
                                "Order Confirmed",
                                "Thank you for your cake order! We are preparing your delicious treats.",
                                order.getUser().getFirstName(),
                                order.getOrderNumber(),
                                new String[][] {
                                                { "Amount", "$" + order.getTotalAmount() },
                                                { "Items", String.valueOf(order.getItems().size()) },
                                                { "Date", dateFormatter.format(
                                                                order.getCreatedAt().atZone(ZoneId.systemDefault())) }
                                },
                                "Processing", "We will notify you when your order is ready for delivery.");

                String sms = String.format("%s Order %s Confirmed! Amount: $%s. We are preparing it now.",
                                ICON_CHECK, order.getOrderNumber(), order.getTotalAmount());

                notificationSender.send(order.getUser().getEmail(), order.getUser().getPhone(),
                                new NotificationMessage("order_confirmed",
                                                "Order Confirmed - " + order.getOrderNumber(), emailHtml, sms));
        }

        public void sendOrderShipped(Order order, String trackingNumber, String carrier) {
                String emailHtml = templateEngine.buildProfessionalEmail(
                                ICON_TRUCK, COLOR_DARK,
                                "Order Shipped",
                                "Your cake order is on its way!",
                                order.getUser().getFirstName(),
                                order.getOrderNumber(),
                                new String[][] {
                                                { "Carrier", carrier },
                                                { "Tracking #", trackingNumber },
                                                { "Destination", order.getDeliveryAddress() }
                                },
                                "In Transit", "Track your delivery on the carrier's website.");

                String sms = String.format("%s Order %s Shipped via %s. Track: %s",
                                ICON_TRUCK, order.getOrderNumber(), carrier, trackingNumber);

                notificationSender.send(order.getUser().getEmail(), order.getUser().getPhone(),
                                new NotificationMessage("order_shipped", "Order Shipped - " + order.getOrderNumber(),
                                                emailHtml, sms));
        }

        public void sendOrderCancelled(Order order, String reason) {
                String emailHtml = templateEngine.buildProfessionalEmail(
                                ICON_CROSS, COLOR_DANGER,
                                "Order Cancelled",
                                "Your order has been cancelled.",
                                order.getUser().getFirstName(),
                                order.getOrderNumber(),
                                new String[][] {
                                                { "Reason", reason },
                                                { "Refund", "Initiated (if applicable)" }
                                },
                                "Refund Info", "Refunds typically process within 3-5 business days.");

                String sms = String.format("%s Order %s Cancelled. Reason: %s.",
                                ICON_CROSS, order.getOrderNumber(), reason);

                notificationSender.send(order.getUser().getEmail(), order.getUser().getPhone(),
                                new NotificationMessage("order_cancelled",
                                                "Order Cancelled - " + order.getOrderNumber(), emailHtml, sms));
        }
}
