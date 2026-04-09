package com.foodbook.controller;

import com.foodbook.model.dto.ApiResponse;
import com.foodbook.model.dto.ReviewDTO;
import com.foodbook.model.dto.ReviewRequest;
import com.foodbook.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<ReviewDTO>> createReview(
            @PathVariable Long orderId,
            @Valid @RequestBody ReviewRequest request) {
        ReviewDTO review = reviewService.createReview(orderId, request);
        return ResponseEntity.ok(ApiResponse.success("Review submitted successfully", review));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<ReviewDTO>>> getRestaurantReviews(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<ReviewDTO> reviews = reviewService.getRestaurantReviews(restaurantId, page, size);
        return ResponseEntity.ok(ApiResponse.success(reviews));
    }
}
