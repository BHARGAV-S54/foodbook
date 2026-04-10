package com.foodbook.model.dto.order;

import com.foodbook.model.dto.address.AddressDTO;
import com.foodbook.model.enums.OrderStatus;
import com.foodbook.model.enums.PaymentMethod;
import com.foodbook.model.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private Double subtotal;
    private Double deliveryFee;
    private Double tax;
    private Double discount;
    private Double total;
    private String promoCode;
    private AddressDTO deliveryAddress;
    private RestaurantSummaryDTO restaurant;
    private List<OrderItemDTO> items;
    private String specialInstructions;
    private LocalDateTime estimatedDeliveryTime;
    private LocalDateTime placedAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
}
