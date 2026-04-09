package com.foodbook.model.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    private Long id;
    private Long menuItemId;
    private String name;
    private String description;
    private Double price;
    private String imageUrl;
    private Integer quantity;
    private String specialInstructions;
    private Double itemTotal;
}
