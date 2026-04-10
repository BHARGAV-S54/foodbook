package com.foodbook.repository;

import com.foodbook.model.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    @Query("SELECT m FROM MenuItem m JOIN FETCH m.category c JOIN FETCH c.restaurant r WHERE m.id = :id")
    Optional<MenuItem> findByIdWithCategoryAndRestaurant(@Param("id") Long id);

    List<MenuItem> findByCategoryIdAndIsAvailableTrueOrderByDisplayOrderAsc(Long categoryId);

    @Query("SELECT m FROM MenuItem m WHERE m.category.restaurant.id = :restaurantId AND m.isAvailable = true")
    List<MenuItem> findAvailableByRestaurantId(@Param("restaurantId") Long restaurantId);

    @Query("SELECT m FROM MenuItem m WHERE m.category.restaurant.id = :restaurantId")
    List<MenuItem> findAllByRestaurantId(@Param("restaurantId") Long restaurantId);

    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "AND m.category.restaurant.id = :restaurantId AND m.isAvailable = true")
    List<MenuItem> searchByNameInRestaurant(@Param("query") String query, @Param("restaurantId") Long restaurantId);
}
