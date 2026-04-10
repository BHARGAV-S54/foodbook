package com.foodbook.service;

import com.foodbook.exception.BadRequestException;
import com.foodbook.exception.ResourceNotFoundException;
import com.foodbook.model.dto.order.*;
import com.foodbook.model.dto.address.AddressDTO;
import com.foodbook.model.entity.*;
import com.foodbook.model.enums.OrderStatus;
import com.foodbook.model.enums.PaymentStatus;
import com.foodbook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final AuthService authService;

    private static final double TAX_RATE = 0.05;

    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        User user = authService.getCurrentUserEntity();

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Address deliveryAddress = addressRepository.findById(request.getDeliveryAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getDeliveryAddressId()));

        if (!deliveryAddress.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Invalid delivery address");
        }

        Restaurant restaurant = cart.getRestaurant();
        double subtotal = cartItems.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        if (restaurant.getMinOrderAmount() != null && subtotal < restaurant.getMinOrderAmount()) {
            throw new BadRequestException("Minimum order amount is " + restaurant.getMinOrderAmount());
        }

        double deliveryFee = restaurant.getDeliveryFee();
        double tax = subtotal * TAX_RATE;
        double discount = 0.0;

        if (request.getPromoCode() != null && !request.getPromoCode().isEmpty()) {
            PromoCode promo = promoCodeRepository.findByCodeIgnoreCase(request.getPromoCode())
                    .orElseThrow(() -> new BadRequestException("Invalid promo code"));

            if (!promo.isValid()) {
                throw new BadRequestException("Promo code is expired or has reached its usage limit");
            }

            discount = promo.calculateDiscount(subtotal);
            promo.setUsedCount(promo.getUsedCount() + 1);
            promoCodeRepository.save(promo);
        }

        double total = subtotal + deliveryFee + tax - discount;

        String orderNumber = generateOrderNumber();

        LocalDateTime estimatedDelivery = LocalDateTime.now()
                .plusMinutes(restaurant.getDeliveryTimeMinutes() != null ?
                        restaurant.getDeliveryTimeMinutes() : 45);

        Order order = Order.builder()
                .user(user)
                .restaurant(restaurant)
                .orderNumber(orderNumber)
                .status(OrderStatus.PENDING)
                .subtotal(subtotal)
                .deliveryFee(deliveryFee)
                .tax(tax)
                .discount(discount)
                .total(total)
                .deliveryAddress(deliveryAddress)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PENDING)
                .promoCode(request.getPromoCode())
                .estimatedDeliveryTime(estimatedDelivery)
                .specialInstructions(request.getSpecialInstructions())
                .build();

        List<OrderItem> orderItems = cartItems.stream()
                .map(cartItem -> OrderItem.builder()
                        .order(null)
                        .menuItem(cartItem.getMenuItem())
                        .itemName(cartItem.getMenuItem().getName())
                        .quantity(cartItem.getQuantity())
                        .price(cartItem.getPrice())
                        .specialInstructions(cartItem.getSpecialInstructions())
                        .build())
                .collect(Collectors.toList());

        order.setOrderItems(orderItems);
        for (OrderItem item : orderItems) {
            item.setOrder(order);
        }

        if (request.getPaymentMethod() == com.foodbook.model.enums.PaymentMethod.ONLINE) {
            order.setPaymentStatus(PaymentStatus.PAID);
        }

        order = orderRepository.save(order);

        cartItemRepository.deleteByCartId(cart.getId());
        cart.setRestaurant(null);
        cartRepository.save(cart);

        return mapToOrderDTO(order);
    }

    public OrderPageResponse getUserOrders(int page, int size) {
        User user = authService.getCurrentUserEntity();
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orderPage = orderRepository.findByUserIdOrderByPlacedAtDesc(user.getId(), pageable);

        List<OrderDTO> content = orderPage.getContent().stream()
                .map(this::mapToOrderDTO)
                .collect(Collectors.toList());

        return OrderPageResponse.builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(orderPage.getTotalElements())
                .totalPages(orderPage.getTotalPages())
                .last(orderPage.isLast())
                .build();
    }

    public List<OrderDTO> getUserAllOrders() {
        User user = authService.getCurrentUserEntity();
        return orderRepository.findByUserIdOrderByPlacedAtDesc(user.getId()).stream()
                .map(this::mapToOrderDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO getOrderById(Long orderId) {
        User user = authService.getCurrentUserEntity();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You don't have access to this order");
        }

        return mapToOrderDTO(order);
    }

    @Transactional
    public OrderDTO cancelOrder(Long orderId) {
        User user = authService.getCurrentUserEntity();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You don't have access to this order");
        }

        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BadRequestException("Cannot cancel order in current status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        order = orderRepository.save(order);
        return mapToOrderDTO(order);
    }

    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);

        switch (newStatus) {
            case CONFIRMED -> order.setConfirmedAt(LocalDateTime.now());
            case DELIVERED -> order.setDeliveredAt(LocalDateTime.now());
            case CANCELLED -> order.setCancelledAt(LocalDateTime.now());
        }

        order = orderRepository.save(order);
        return mapToOrderDTO(order);
    }

    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        boolean valid = switch (current) {
            case PENDING -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED;
            case PREPARING -> next == OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> next == OrderStatus.DELIVERED;
            default -> false;
        };

        if (!valid) {
            throw new BadRequestException("Invalid status transition from " + current + " to " + next);
        }
    }

    private String generateOrderNumber() {
        return "FB" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private OrderDTO mapToOrderDTO(Order order) {
        RestaurantSummaryDTO restaurantSummary = RestaurantSummaryDTO.builder()
                .id(order.getRestaurant().getId())
                .name(order.getRestaurant().getName())
                .imageUrl(order.getRestaurant().getImageUrl())
                .address(order.getRestaurant().getAddress())
                .build();

        AddressDTO addressDTO = AddressDTO.builder()
                .id(order.getDeliveryAddress().getId())
                .label(order.getDeliveryAddress().getLabel())
                .streetAddress(order.getDeliveryAddress().getStreetAddress())
                .city(order.getDeliveryAddress().getCity())
                .state(order.getDeliveryAddress().getState())
                .zipCode(order.getDeliveryAddress().getZipCode())
                .isDefault(order.getDeliveryAddress().getIsDefault())
                .build();

        List<OrderItemDTO> items = order.getOrderItems().stream()
                .map(item -> OrderItemDTO.builder()
                        .id(item.getId())
                        .menuItemId(item.getMenuItem().getId())
                        .itemName(item.getItemName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .specialInstructions(item.getSpecialInstructions())
                        .rating(item.getRating())
                        .itemTotal(item.getPrice() * item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .subtotal(order.getSubtotal())
                .deliveryFee(order.getDeliveryFee())
                .tax(order.getTax())
                .discount(order.getDiscount())
                .total(order.getTotal())
                .promoCode(order.getPromoCode())
                .deliveryAddress(addressDTO)
                .restaurant(restaurantSummary)
                .items(items)
                .specialInstructions(order.getSpecialInstructions())
                .estimatedDeliveryTime(order.getEstimatedDeliveryTime())
                .placedAt(order.getPlacedAt())
                .confirmedAt(order.getConfirmedAt())
                .deliveredAt(order.getDeliveredAt())
                .cancelledAt(order.getCancelledAt())
                .cancellationReason(order.getCancellationReason())
                .build();
    }
}
