package com.foodbook.service;

import com.foodbook.exception.BadRequestException;
import com.foodbook.model.dto.PromoValidationRequest;
import com.foodbook.model.dto.PromoValidationResponse;
import com.foodbook.model.entity.PromoCode;
import com.foodbook.repository.PromoCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PromoService {

    private final PromoCodeRepository promoCodeRepository;

    public PromoValidationResponse validatePromoCode(PromoValidationRequest request) {
        PromoCode promo = promoCodeRepository.findByCodeIgnoreCase(request.getCode())
                .orElseThrow(() -> new BadRequestException("Invalid promo code"));

        if (!promo.isValid()) {
            return PromoValidationResponse.builder()
                    .valid(false)
                    .code(request.getCode())
                    .message("Promo code is expired or has reached its usage limit")
                    .build();
        }

        double calculatedDiscount = promo.calculateDiscount(request.getOrderAmount());

        return PromoValidationResponse.builder()
                .valid(true)
                .code(promo.getCode())
                .description(promo.getDescription())
                .discountType(promo.getDiscountType())
                .discountValue(promo.getDiscountValue())
                .minOrderAmount(promo.getMinOrderAmount())
                .maxDiscount(promo.getMaxDiscount())
                .calculatedDiscount(calculatedDiscount)
                .message("Promo code applied successfully")
                .build();
    }
}
