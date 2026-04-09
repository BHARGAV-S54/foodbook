package com.foodbook.service;

import com.foodbook.exception.ResourceNotFoundException;
import com.foodbook.model.dto.ReviewDTO;
import com.foodbook.model.dto.ReviewRequest;
import com.foodbook.model.entity.Order;
import com.foodbook.model.entity.Restaurant;
import com.foodbook.model.entity.Review;
import com.foodbook.model.entity.User;
import com.foodbook.model.enums.OrderStatus;
import com.foodbook.repository.OrderRepository;
import com.foodbook.repository.RestaurantRepository;
import com.foodbook.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final AuthService authService;

    @Transactional
    public ReviewDTO createReview(Long orderId, ReviewRequest request) {
        User user = authService.getCurrentUserEntity();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new ResourceNotFoundException("Can only review delivered orders");
        }

        if (reviewRepository.existsByOrderId(orderId)) {
            throw new ResourceNotFoundException("Order already reviewed");
        }

        Restaurant restaurant = order.getRestaurant();

        Review review = Review.builder()
                .user(user)
                .restaurant(restaurant)
                .order(order)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        review = reviewRepository.save(review);

        updateRestaurantRating(restaurant.getId());

        return mapToDTO(review);
    }

    public List<ReviewDTO> getRestaurantReviews(Long restaurantId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Review> reviewPage = reviewRepository
                .findByRestaurantIdAndIsVisibleTrueOrderByCreatedAtDesc(restaurantId, pageable);

        return reviewPage.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private void updateRestaurantRating(Long restaurantId) {
        Double avgRating = reviewRepository.getAverageRatingByRestaurantId(restaurantId);
        Long count = reviewRepository.countVisibleByRestaurantId(restaurantId);

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        restaurant.setRating(avgRating != null ? avgRating : 0.0);
        restaurant.setRatingCount(count != null ? count.intValue() : 0);

        restaurantRepository.save(restaurant);
    }

    private ReviewDTO mapToDTO(Review review) {
        return ReviewDTO.builder()
                .id(review.getId())
                .userId(review.getUser().getId())
                .userName(review.getUser().getFullName())
                .restaurantId(review.getRestaurant().getId())
                .orderId(review.getOrder().getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
