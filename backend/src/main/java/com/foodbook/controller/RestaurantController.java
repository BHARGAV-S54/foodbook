package com.foodbook.controller;

import com.foodbook.model.dto.ApiResponse;
import com.foodbook.model.dto.restaurant.RestaurantDTO;
import com.foodbook.model.dto.restaurant.RestaurantPageResponse;
import com.foodbook.model.enums.PriceRange;
import com.foodbook.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping
    public ResponseEntity<ApiResponse<RestaurantPageResponse>> getRestaurants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "rating") String sortBy) {
        RestaurantPageResponse response = restaurantService.getRestaurants(page, size, sortBy);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<RestaurantPageResponse>> searchRestaurants(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        RestaurantPageResponse response = restaurantService.searchRestaurants(q, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/cuisine/{cuisineType}")
    public ResponseEntity<ApiResponse<RestaurantPageResponse>> getByCuisine(
            @PathVariable String cuisineType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        RestaurantPageResponse response = restaurantService.getRestaurantsByCuisine(cuisineType, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/price/{priceRange}")
    public ResponseEntity<ApiResponse<RestaurantPageResponse>> getByPriceRange(
            @PathVariable PriceRange priceRange,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        RestaurantPageResponse response = restaurantService.getRestaurantsByPriceRange(priceRange, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RestaurantDTO>> getRestaurantById(@PathVariable Long id) {
        RestaurantDTO restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(ApiResponse.success(restaurant));
    }

    @GetMapping("/cuisines")
    public ResponseEntity<ApiResponse<List<String>>> getCuisineTypes() {
        List<String> cuisines = restaurantService.getAllCuisineTypes();
        return ResponseEntity.ok(ApiResponse.success(cuisines));
    }

    @GetMapping("/cities")
    public ResponseEntity<ApiResponse<List<String>>> getCities() {
        List<String> cities = restaurantService.getAllCities();
        return ResponseEntity.ok(ApiResponse.success(cities));
    }
}
