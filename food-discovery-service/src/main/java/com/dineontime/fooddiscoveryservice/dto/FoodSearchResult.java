package com.dineontime.fooddiscoveryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Mirrors restaurant-service's MenuSearchResultDto, plus a computed distanceKm. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodSearchResult {
    private Long menuItemId;
    private String dishName;
    private String description;
    private BigDecimal price;
    private String category;
    private Integer prepTimeMinutes;
    private String imageUrl;
    private Long restaurantId;
    private String restaurantName;
    private String restaurantAddress;
    private String restaurantCity;
    private Double restaurantLatitude;
    private Double restaurantLongitude;
    private Double distanceKm;
    private boolean restaurantActive;
}
