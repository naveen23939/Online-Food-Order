package com.dineontime.restaurantservice.dto;

import com.dineontime.restaurantservice.entity.MenuCategory;
import com.dineontime.restaurantservice.entity.MenuItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private MenuCategory category;
    private Boolean available;
    private Integer prepTimeMinutes;
    private String imageUrl;

    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getName(), item.getDescription(), item.getPrice(),
                item.getCategory(), item.getAvailable(), item.getPrepTimeMinutes(), item.getImageUrl());
    }
}
