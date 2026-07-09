package com.dineontime.fooddiscoveryservice.client;

import com.dineontime.fooddiscoveryservice.dto.MenuSearchResultDto;
import com.dineontime.fooddiscoveryservice.dto.RestaurantDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign client into restaurant-service, resolved via Eureka by service
 * name (no hardcoded host:port). Falls back to RestaurantClientFallback
 * if restaurant-service is unreachable, so search degrades gracefully
 * instead of taking the whole discovery flow down with it.
 */
@FeignClient(name = "restaurant-service", fallback = RestaurantClientFallback.class)
public interface RestaurantClient {

    @GetMapping("/api/restaurants/nearby")
    List<RestaurantDto> getNearby(@RequestParam("lat") double lat,
                                   @RequestParam("lng") double lng,
                                   @RequestParam("radius") double radius);

    @GetMapping("/api/restaurants/{id}")
    RestaurantDto getById(@PathVariable("id") Long id);

    @GetMapping("/api/restaurants/menu/search")
    List<MenuSearchResultDto> searchMenu(@RequestParam("name") String name);
}
