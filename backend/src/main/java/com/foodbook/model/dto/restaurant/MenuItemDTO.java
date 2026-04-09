package com.foodbook.model.dto.restaurant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemDTO {
    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private Double price;
    private String imageUrl;
    private Boolean isVeg;
    private Boolean isAvailable;
    private Double rating;
    private Integer ratingCount;
    private Integer prepTimeMinutes;
}
