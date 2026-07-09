package com.dineontime.fooddiscoveryservice.client;

import com.dineontime.fooddiscoveryservice.dto.MenuSearchResultDto;
import com.dineontime.fooddiscoveryservice.dto.RestaurantDto;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class RestaurantClientFallback implements RestaurantClient {

    @Override
    public List<RestaurantDto> getNearby(double lat, double lng, double radius) {
        return Collections.emptyList();
    }

    @Override
    public RestaurantDto getById(Long id) {
        return null;
    }

    @Override
    public List<MenuSearchResultDto> searchMenu(String name) {
        return Collections.emptyList();
    }
}
