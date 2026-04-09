package com.foodbook.repository;

import com.foodbook.model.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByRestaurantIdAndIsVisibleTrueOrderByCreatedAtDesc(Long restaurantId, Pageable pageable);

    List<Review> findByOrderId(Long orderId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.restaurant.id = :restaurantId AND r.isVisible = true")
    Double getAverageRatingByRestaurantId(@Param("restaurantId") Long restaurantId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.restaurant.id = :restaurantId AND r.isVisible = true")
    Long countVisibleByRestaurantId(@Param("restaurantId") Long restaurantId);

    boolean existsByOrderId(Long orderId);
}
