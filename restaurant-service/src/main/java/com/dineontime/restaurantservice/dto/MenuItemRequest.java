package com.dineontime.restaurantservice.dto;

import com.dineontime.restaurantservice.entity.MenuCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItemRequest {
    @NotBlank
    private String name;
    private String description;
    @NotNull @Positive
    private BigDecimal price;
    @NotNull
    private MenuCategory category;
    private Boolean available = true;
    private Integer prepTimeMinutes;
    private String imageUrl;
}
