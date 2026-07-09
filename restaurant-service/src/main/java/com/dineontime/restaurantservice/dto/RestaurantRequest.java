package com.dineontime.restaurantservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RestaurantRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String address;
    @NotBlank
    private String city;
    private String phone;
    private String description;
    @NotNull
    private Double latitude;
    @NotNull
    private Double longitude;
}
