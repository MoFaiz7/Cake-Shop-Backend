package com.cakeshop.service.impl;

import com.cakeshop.dto.request.OrderRequest;
import com.cakeshop.dto.response.OrderResponse;
import com.cakeshop.entity.*;
import com.cakeshop.enums.OrderStatus;
import com.cakeshop.enums.PaymentStatus;
import com.cakeshop.enums.ShipmentStatus;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.repository.*;
import com.cakeshop.service.OrderService;
import com.cakeshop.specification.OrderSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

        private final OrderRepository orderRepository;
        private final CartRepository cartRepository;
        private final UserRepository userRepository;
        private final PaymentRepository paymentRepository;
        private final ShipmentRepository shipmentRepository;
        private final OrderMapper orderMapper;

        @Override
        public OrderResponse create(Long userId, OrderRequest request) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

                ShoppingCart cart = cartRepository.findByUserId(userId)
                                .orElseThrow(() -> new BadRequestException("Cart is empty"));

                if (cart.getItems() == null || cart.getItems().isEmpty()) {
                        throw new BadRequestException("Cart is empty");
                }

                // Create order
                Order order = Order.builder()
                                .orderNumber(generateOrderNumber())
                                .user(user)
                                .status(OrderStatus.PENDING)
                                .deliveryAddress(request.getDeliveryAddress())
                                .deliveryCity(request.getDeliveryCity())
                                .deliveryState(request.getDeliveryState())
                                .deliveryPincode(request.getDeliveryPincode())
                                .deliveryPhone(request.getDeliveryPhone())
                                .recipientName(request.getRecipientName())
                                .specialInstructions(request.getSpecialInstructions())
                                .build();

                BigDecimal subtotal = BigDecimal.ZERO;

                // Convert cart items to order items
                for (CartItem cartItem : cart.getItems()) {
                        OrderItem orderItem;

                        if (cartItem.isCustomCake()) {
                                // Build order item for custom cake
                                orderItem = buildCustomCakeOrderItem(cartItem);
                        } else {
                                // Build order item for regular cake
                                orderItem = buildRegularCakeOrderItem(cartItem);
                        }

                        order.addItem(orderItem);
                        subtotal = subtotal.add(orderItem.getItemTotal());
                }

                BigDecimal deliveryCharge = BigDecimal.valueOf(50); // Fixed delivery charge
                order.setSubtotal(subtotal);
                order.setDeliveryCharge(deliveryCharge);
                order.setDiscount(BigDecimal.ZERO);
                order.setTotalAmount(subtotal.add(deliveryCharge));

                order = orderRepository.save(order);

                // Create payment
                Payment payment = Payment.builder()
                                .order(order)
                                .status(PaymentStatus.PENDING)
                                .amount(order.getTotalAmount())
                                .paymentMethod(request.getPaymentMethod())
                                .build();
                paymentRepository.save(payment);

                // Create shipment
                Shipment shipment = Shipment.builder()
                                .order(order)
                                .status(ShipmentStatus.PENDING)
                                .build();
                shipmentRepository.save(shipment);

                // Clear cart
                cart.clearItems();
                cartRepository.save(cart);

                return orderMapper.toResponse(order);
        }

        @Override
        @Transactional(readOnly = true)
        public OrderResponse getById(Long id) {
                Order order = orderRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
                return orderMapper.toResponse(order);
        }

        @Override
        @Transactional(readOnly = true)
        public OrderResponse getByOrderNumber(String orderNumber) {
                Order order = orderRepository.findByOrderNumber(orderNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));
                return orderMapper.toResponse(order);
        }

        @Override
        @Transactional(readOnly = true)
        public Page<OrderResponse> getByUser(Long userId, Pageable pageable) {
                return orderRepository.findByUserId(userId, pageable).map(orderMapper::toResponse);
        }

        @Override
        @Transactional(readOnly = true)
        public Page<OrderResponse> getAll(Pageable pageable) {
                return orderRepository.findAll(pageable).map(orderMapper::toResponse);
        }

        @Override
        @Transactional(readOnly = true)
        public Page<OrderResponse> search(
                        Long userId,
                        OrderStatus status,
                        String orderNumber,
                        LocalDateTime startDate,
                        LocalDateTime endDate,
                        Pageable pageable) {

                Specification<Order> spec = Specification.where(OrderSpecification.hasUser(userId))
                                .and(OrderSpecification.hasStatus(status))
                                .and(OrderSpecification.hasOrderNumber(orderNumber))
                                .and(OrderSpecification.createdBetween(startDate, endDate));

                return orderRepository.findAll(spec, pageable).map(orderMapper::toResponse);
        }

        @Override
        public OrderResponse updateStatus(Long id, OrderStatus status) {
                Order order = orderRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
                order.setStatus(status);
                order = orderRepository.save(order);
                return orderMapper.toResponse(order);
        }

        @Override
        public OrderResponse cancel(Long id) {
                Order order = orderRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));

                if (order.getStatus() == OrderStatus.DELIVERED) {
                        throw new BadRequestException("Cannot cancel a delivered order");
                }

                order.setStatus(OrderStatus.CANCELLED);
                order = orderRepository.save(order);
                return orderMapper.toResponse(order);
        }

        /**
         * Build an OrderItem for a regular catalog cake.
         */
        private OrderItem buildRegularCakeOrderItem(CartItem cartItem) {
                BigDecimal addonsTotal = cartItem.getSelectedAddons().stream()
                                .map(Addon::getPrice)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal itemTotal = cartItem.getVariant().getPrice()
                                .add(addonsTotal)
                                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

                return OrderItem.builder()
                                .itemType(com.cakeshop.enums.CartItemType.REGULAR)
                                .cakeId(cartItem.getCake().getId())
                                .cakeName(cartItem.getCake().getName())
                                .cakeSku(cartItem.getCake().getSku())
                                .cakeImageUrl(cartItem.getCake().getImageUrl())
                                .variantId(cartItem.getVariant().getId())
                                .variantSize(cartItem.getVariant().getSize())
                                .variantPrice(cartItem.getVariant().getPrice())
                                .quantity(cartItem.getQuantity())
                                .eggless(cartItem.isEggless())
                                .addons(cartItem.getSelectedAddons())
                                .addonsTotal(addonsTotal)
                                .itemTotal(itemTotal)
                                .build();
        }

        /**
         * Build an OrderItem for a custom cake.
         * Stores custom cake config as JSON snapshot for historical accuracy.
         */
        private OrderItem buildCustomCakeOrderItem(CartItem cartItem) {
                CustomCakeConfig config = cartItem.getCustomCakeConfig();

                BigDecimal addonsTotal = config.getAddons().stream()
                                .map(Addon::getPrice)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal itemTotal = config.calculateTotal()
                                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

                // Build JSON snapshot (simplified - could use Jackson ObjectMapper for full
                // serialization)
                String configJson = String.format(
                                "{\"shape\":\"%s\",\"size\":\"%s\",\"layers\":%d,\"flavor\":\"%s\",\"frostingType\":\"%s\"}",
                                config.getShape(),
                                config.getSize(),
                                config.getLayers(),
                                config.getFlavor() != null ? config.getFlavor().getName() : "",
                                config.getFrostingType());

                return OrderItem.builder()
                                .itemType(com.cakeshop.enums.CartItemType.CUSTOM)
                                .cakeName(config.getDisplayName())
                                .customCakeConfigJson(configJson)
                                .customCakeShape(config.getShape().name())
                                .customCakeSize(config.getSize())
                                .customCakeLayers(config.getLayers())
                                .customCakeFlavor(config.getFlavor() != null ? config.getFlavor().getName() : null)
                                .customCakeFillingFlavor(
                                                config.getFillingFlavor() != null ? config.getFillingFlavor().getName()
                                                                : null)
                                .customCakeFrostingType(config.getFrostingType().name())
                                .customCakeFrostingColor(config.getFrostingColor())
                                .customCakeMessage(config.getCustomMessage())
                                .customCakeReferencePhotoUrl(config.getReferencePhotoUrl())
                                .customCakeSpecialInstructions(config.getSpecialInstructions())
                                .customCakeVegan(config.isVegan())
                                .customCakeGlutenFree(config.isGlutenFree())
                                .customCakeSugarFree(config.isSugarFree())
                                .quantity(cartItem.getQuantity())
                                .eggless(config.isEggless())
                                .addons(config.getAddons())
                                .addonsTotal(addonsTotal)
                                .itemTotal(itemTotal)
                                .build();
        }

        private String generateOrderNumber() {
                return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
}
