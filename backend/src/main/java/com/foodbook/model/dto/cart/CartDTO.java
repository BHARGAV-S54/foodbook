package com.foodbook.model.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private Long id;
    private Long userId;
    private Long restaurantId;
    private String restaurantName;
    private Double deliveryFee;
    private List<CartItemDTO> items;
    private Double subtotal;
    private Integer totalItems;
    private Double total;
}
