package com.dineontime.restaurantservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Flattened "dish + its restaurant" shape returned by
 * GET /api/restaurants/menu/search — purpose-built for the
 * Food Discovery Service to consume via Feign and re-expose as
 * GET /api/food/search.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuSearchResultDto {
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
    private boolean restaurantActive;
}
