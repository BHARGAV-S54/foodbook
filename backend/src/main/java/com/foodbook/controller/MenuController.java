package com.foodbook.controller;

import com.foodbook.model.dto.ApiResponse;
import com.foodbook.model.dto.restaurant.CategoryDTO;
import com.foodbook.model.dto.restaurant.MenuItemDTO;
import com.foodbook.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final RestaurantService restaurantService;

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<MenuItemDTO>>> getRestaurantMenu(@PathVariable Long restaurantId) {
        List<MenuItemDTO> menu = restaurantService.getMenuByRestaurant(restaurantId);
        return ResponseEntity.ok(ApiResponse.success(menu));
    }

    @GetMapping("/categories/{restaurantId}")
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getCategories(@PathVariable Long restaurantId) {
        List<CategoryDTO> categories = restaurantService.getCategoriesByRestaurant(restaurantId);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
}
