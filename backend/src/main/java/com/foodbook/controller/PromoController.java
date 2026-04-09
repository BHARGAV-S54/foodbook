package com.foodbook.controller;

import com.foodbook.model.dto.ApiResponse;
import com.foodbook.model.dto.PromoValidationRequest;
import com.foodbook.model.dto.PromoValidationResponse;
import com.foodbook.service.PromoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promo")
@RequiredArgsConstructor
public class PromoController {

    private final PromoService promoService;

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<PromoValidationResponse>> validatePromoCode(
            @Valid @RequestBody PromoValidationRequest request) {
        PromoValidationResponse response = promoService.validatePromoCode(request);
        if (response.isValid()) {
            return ResponseEntity.ok(ApiResponse.success("Promo code is valid", response));
        } else {
            return ResponseEntity.ok(ApiResponse.error(response.getMessage()));
        }
    }
}
