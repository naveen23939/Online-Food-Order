package com.dineontime.restaurantservice.repository;

import com.dineontime.restaurantservice.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByOwnerUserId(Long ownerUserId);
}
