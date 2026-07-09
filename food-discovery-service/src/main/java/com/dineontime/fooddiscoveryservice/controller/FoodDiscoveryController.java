package com.dineontime.fooddiscoveryservice.controller;

import com.dineontime.fooddiscoveryservice.client.RestaurantClient;
import com.dineontime.fooddiscoveryservice.config.GeoUtils;
import com.dineontime.fooddiscoveryservice.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/food")
@RequiredArgsConstructor
public class FoodDiscoveryController {

    private final RestaurantClient restaurantClient;

    /** Search dishes by name across every restaurant, closest first. */
    @GetMapping("/search")
    public FoodSearchResponse search(@RequestParam String name,
                                      @RequestParam double lat,
                                      @RequestParam double lng) {
        List<FoodSearchResult> results = restaurantClient.searchMenu(name).stream()
                .filter(MenuSearchResultDto::isRestaurantActive)
                .map(dto -> toResult(dto, lat, lng))
                .sorted(Comparator.comparingDouble(FoodSearchResult::getDistanceKm))
                .toList();

        String message = results.isEmpty()
                ? "No results for '" + name + "' near your location"
                : "Found " + results.size() + " result(s) for '" + name + "' near your location";

        return new FoodSearchResponse(name, results.size(), message, results);
    }

    /** Home screen: nearby restaurants (no menu payload — list view). */
    @GetMapping("/nearby")
    public List<RestaurantDto> nearby(@RequestParam double lat,
                                       @RequestParam double lng,
                                       @RequestParam(defaultValue = "10") double radius) {
        return restaurantClient.getNearby(lat, lng, radius);
    }

    /** Restaurant detail with full menu (drill-in from search or nearby list). */
    @GetMapping("/restaurants/{id}")
    public RestaurantDto restaurantDetail(@PathVariable Long id) {
        return restaurantClient.getById(id);
    }

    /** Browse by category, e.g. BIRYANI, within radius. */
    @GetMapping("/category")
    public FoodSearchResponse byCategory(@RequestParam String name,
                                          @RequestParam double lat,
                                          @RequestParam double lng) {
        // Reuses the same search-by-name pipeline against restaurant-service's dish index,
        // then filters down to items whose category matches.
        List<FoodSearchResult> results = restaurantClient.searchMenu("").stream()
                .filter(MenuSearchResultDto::isRestaurantActive)
                .filter(dto -> dto.getCategory().equalsIgnoreCase(name))
                .map(dto -> toResult(dto, lat, lng))
                .sorted(Comparator.comparingDouble(FoodSearchResult::getDistanceKm))
                .toList();

        return new FoodSearchResponse(name, results.size(),
                "Found " + results.size() + " item(s) in category '" + name + "'", results);
    }

    @GetMapping("/health")
    public String health() {
        return "food-discovery-service is up";
    }

    private FoodSearchResult toResult(MenuSearchResultDto dto, double lat, double lng) {
        double distance = GeoUtils.distanceKm(lat, lng, dto.getRestaurantLatitude(), dto.getRestaurantLongitude());
        return new FoodSearchResult(
                dto.getMenuItemId(), dto.getDishName(), dto.getDescription(), dto.getPrice(),
                dto.getCategory(), dto.getPrepTimeMinutes(), dto.getImageUrl(),
                dto.getRestaurantId(), dto.getRestaurantName(), dto.getRestaurantAddress(), dto.getRestaurantCity(),
                dto.getRestaurantLatitude(), dto.getRestaurantLongitude(),
                Math.round(distance * 100.0) / 100.0, dto.isRestaurantActive()
        );
    }
}
