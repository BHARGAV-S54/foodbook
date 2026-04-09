package com.foodbook.service;

import com.foodbook.exception.ResourceNotFoundException;
import com.foodbook.model.dto.restaurant.CategoryDTO;
import com.foodbook.model.dto.restaurant.MenuItemDTO;
import com.foodbook.model.dto.restaurant.RestaurantDTO;
import com.foodbook.model.dto.restaurant.RestaurantPageResponse;
import com.foodbook.model.entity.Category;
import com.foodbook.model.entity.MenuItem;
import com.foodbook.model.entity.Restaurant;
import com.foodbook.model.enums.PriceRange;
import com.foodbook.repository.CategoryRepository;
import com.foodbook.repository.MenuItemRepository;
import com.foodbook.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    public RestaurantPageResponse getRestaurants(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, sortBy));
        Page<Restaurant> restaurantPage = restaurantRepository.findByIsActiveTrue(pageable);

        List<RestaurantDTO> content = restaurantPage.getContent().stream()
                .map(this::mapToRestaurantDTO)
                .collect(Collectors.toList());

        return RestaurantPageResponse.builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(restaurantPage.getTotalElements())
                .totalPages(restaurantPage.getTotalPages())
                .last(restaurantPage.isLast())
                .build();
    }

    public RestaurantPageResponse searchRestaurants(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Restaurant> restaurantPage = restaurantRepository.searchByNameOrCuisine(query, pageable);

        List<RestaurantDTO> content = restaurantPage.getContent().stream()
                .map(this::mapToRestaurantDTO)
                .collect(Collectors.toList());

        return RestaurantPageResponse.builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(restaurantPage.getTotalElements())
                .totalPages(restaurantPage.getTotalPages())
                .last(restaurantPage.isLast())
                .build();
    }

    public RestaurantPageResponse getRestaurantsByCuisine(String cuisineType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Restaurant> restaurantPage = restaurantRepository
                .findByIsActiveTrueAndCuisineTypeIgnoreCase(cuisineType, pageable);

        List<RestaurantDTO> content = restaurantPage.getContent().stream()
                .map(this::mapToRestaurantDTO)
                .collect(Collectors.toList());

        return RestaurantPageResponse.builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(restaurantPage.getTotalElements())
                .totalPages(restaurantPage.getTotalPages())
                .last(restaurantPage.isLast())
                .build();
    }

    public RestaurantPageResponse getRestaurantsByPriceRange(PriceRange priceRange, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Restaurant> restaurantPage = restaurantRepository
                .findByIsActiveTrueAndPriceRange(priceRange, pageable);

        List<RestaurantDTO> content = restaurantPage.getContent().stream()
                .map(this::mapToRestaurantDTO)
                .collect(Collectors.toList());

        return RestaurantPageResponse.builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(restaurantPage.getTotalElements())
                .totalPages(restaurantPage.getTotalPages())
                .last(restaurantPage.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public RestaurantDTO getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", id));

        RestaurantDTO dto = mapToRestaurantDTO(restaurant);

        List<Category> categories = categoryRepository
                .findByRestaurantIdAndIsActiveTrueOrderByDisplayOrderAsc(id);

        dto.setCategories(categories.stream()
                .map(this::mapToCategoryDTO)
                .collect(Collectors.toList()));

        return dto;
    }

    public List<CategoryDTO> getCategoriesByRestaurant(Long restaurantId) {
        List<Category> categories = categoryRepository
                .findByRestaurantIdAndIsActiveTrueOrderByDisplayOrderAsc(restaurantId);
        return categories.stream()
                .map(this::mapToCategoryDTO)
                .collect(Collectors.toList());
    }

    public List<MenuItemDTO> getMenuByRestaurant(Long restaurantId) {
        List<MenuItem> items = menuItemRepository.findAvailableByRestaurantId(restaurantId);
        return items.stream()
                .map(this::mapToMenuItemDTO)
                .collect(Collectors.toList());
    }

    public List<String> getAllCuisineTypes() {
        return restaurantRepository.findDistinctCuisineTypes();
    }

    public List<String> getAllCities() {
        return restaurantRepository.findDistinctCities();
    }

    private RestaurantDTO mapToRestaurantDTO(Restaurant restaurant) {
        return RestaurantDTO.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .description(restaurant.getDescription())
                .cuisineType(restaurant.getCuisineType())
                .address(restaurant.getAddress())
                .city(restaurant.getCity())
                .latitude(restaurant.getLatitude())
                .longitude(restaurant.getLongitude())
                .phone(restaurant.getPhone())
                .email(restaurant.getEmail())
                .rating(restaurant.getRating())
                .ratingCount(restaurant.getRatingCount())
                .priceRange(restaurant.getPriceRange())
                .deliveryTimeMinutes(restaurant.getDeliveryTimeMinutes())
                .deliveryFee(restaurant.getDeliveryFee())
                .minOrderAmount(restaurant.getMinOrderAmount())
                .imageUrl(restaurant.getImageUrl())
                .openingTime(restaurant.getOpeningTime())
                .closingTime(restaurant.getClosingTime())
                .isActive(restaurant.getIsActive())
                .createdAt(restaurant.getCreatedAt())
                .build();
    }

    private CategoryDTO mapToCategoryDTO(Category category) {
        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .displayOrder(category.getDisplayOrder())
                .items(category.getMenuItems().stream()
                        .filter(MenuItem::getIsAvailable)
                        .map(this::mapToMenuItemDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    private MenuItemDTO mapToMenuItemDTO(MenuItem item) {
        return MenuItemDTO.builder()
                .id(item.getId())
                .categoryId(item.getCategory().getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .imageUrl(item.getImageUrl())
                .isVeg(item.getIsVeg())
                .isAvailable(item.getIsAvailable())
                .rating(item.getRating())
                .ratingCount(item.getRatingCount())
                .prepTimeMinutes(item.getPrepTimeMinutes())
                .build();
    }
}
