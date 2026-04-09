package com.foodbook.model.dto.restaurant;

import com.foodbook.model.enums.PriceRange;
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
public class RestaurantDTO {
    private Long id;
    private String name;
    private String description;
    private String cuisineType;
    private String address;
    private String city;
    private Double latitude;
    private Double longitude;
    private String phone;
    private String email;
    private Double rating;
    private Integer ratingCount;
    private PriceRange priceRange;
    private Integer deliveryTimeMinutes;
    private Double deliveryFee;
    private Double minOrderAmount;
    private String imageUrl;
    private String openingTime;
    private String closingTime;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private List<CategoryDTO> categories;
}
