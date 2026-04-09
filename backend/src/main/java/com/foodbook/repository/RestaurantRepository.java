package com.foodbook.repository;

import com.foodbook.model.entity.Restaurant;
import com.foodbook.model.enums.PriceRange;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    Page<Restaurant> findByIsActiveTrue(Pageable pageable);

    Page<Restaurant> findByIsActiveTrueAndCityIgnoreCase(String city, Pageable pageable);

    @Query("SELECT r FROM Restaurant r WHERE r.isActive = true AND " +
           "(LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.cuisineType) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Restaurant> searchByNameOrCuisine(@Param("query") String query, Pageable pageable);

    Page<Restaurant> findByIsActiveTrueAndCuisineTypeIgnoreCase(String cuisineType, Pageable pageable);

    Page<Restaurant> findByIsActiveTrueAndPriceRange(PriceRange priceRange, Pageable pageable);

    @Query("SELECT DISTINCT r.cuisineType FROM Restaurant r WHERE r.isActive = true ORDER BY r.cuisineType")
    List<String> findDistinctCuisineTypes();

    @Query("SELECT DISTINCT r.city FROM Restaurant r WHERE r.isActive = true ORDER BY r.city")
    List<String> findDistinctCities();

    @Query("SELECT r FROM Restaurant r WHERE r.isActive = true AND r.rating >= :minRating ORDER BY r.rating DESC")
    Page<Restaurant> findTopRated(@Param("minRating") Double minRating, Pageable pageable);

    List<Restaurant> findByOwnerId(Long ownerId);
}
