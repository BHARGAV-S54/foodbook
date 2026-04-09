package com.foodbook.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoValidationRequest {

    @NotBlank(message = "Promo code is required")
    private String code;

    private Double orderAmount;
}
