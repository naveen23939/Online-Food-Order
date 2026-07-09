package com.dineontime.restaurantservice.controller;

import com.dineontime.restaurantservice.config.GeoUtils;
import com.dineontime.restaurantservice.dto.*;
import com.dineontime.restaurantservice.entity.MenuItem;
import com.dineontime.restaurantservice.entity.Restaurant;
import com.dineontime.restaurantservice.repository.MenuItemRepository;
import com.dineontime.restaurantservice.repository.RestaurantRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    /** Owner: register a new restaurant. X-User-Id is forwarded by the Gateway from the JWT. */
    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Valid @RequestBody RestaurantRequest request,
                                                       @RequestHeader("X-User-Id") Long ownerUserId) {
        Restaurant restaurant = Restaurant.builder()
                .ownerUserId(ownerUserId)
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .phone(request.getPhone())
                .description(request.getDescription())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();

        Restaurant saved = restaurantRepository.save(restaurant);
        return ResponseEntity.status(HttpStatus.CREATED).body(RestaurantResponse.summary(saved));
    }

    /** Public: nearby restaurants sorted by distance. */
    @GetMapping("/nearby")
    public List<RestaurantResponse> nearby(@RequestParam double lat,
                                            @RequestParam double lng,
                                            @RequestParam(defaultValue = "10") double radius) {
        return restaurantRepository.findAll().stream()
                .filter(r -> GeoUtils.distanceKm(lat, lng, r.getLatitude(), r.getLongitude()) <= radius)
                .sorted(Comparator.comparingDouble(r -> GeoUtils.distanceKm(lat, lng, r.getLatitude(), r.getLongitude())))
                .map(RestaurantResponse::summary)
                .toList();
    }

    /** Owner: their own restaurants. */
    @GetMapping("/my")
    public List<RestaurantResponse> myRestaurants(@RequestHeader("X-User-Id") Long ownerUserId) {
        return restaurantRepository.findByOwnerUserId(ownerUserId).stream()
                .map(RestaurantResponse::summary)
                .toList();
    }

    /** Public: full restaurant detail including menu. */
    @GetMapping("/{id}")
    public RestaurantResponse getOne(@PathVariable Long id) {
        return RestaurantResponse.detail(findRestaurantOrThrow(id));
    }

    /** Owner: update restaurant info. */
    @PutMapping("/{id}")
    public RestaurantResponse update(@PathVariable Long id, @Valid @RequestBody RestaurantRequest request) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setCity(request.getCity());
        restaurant.setPhone(request.getPhone());
        restaurant.setDescription(request.getDescription());
        restaurant.setLatitude(request.getLatitude());
        restaurant.setLongitude(request.getLongitude());
        return RestaurantResponse.summary(restaurantRepository.save(restaurant));
    }

    /** Owner: add a menu item. */
    @PostMapping("/{id}/menu")
    public ResponseEntity<MenuItemResponse> addMenuItem(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        MenuItem item = MenuItem.builder()
                .restaurant(restaurant)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .available(request.getAvailable() == null || request.getAvailable())
                .prepTimeMinutes(request.getPrepTimeMinutes())
                .imageUrl(request.getImageUrl())
                .build();

        MenuItem saved = menuItemRepository.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(MenuItemResponse.from(saved));
    }

    /** Customer: available menu only. */
    @GetMapping("/{id}/menu")
    public List<MenuItemResponse> getMenu(@PathVariable Long id) {
        return menuItemRepository.findByRestaurantId(id).stream()
                .filter(MenuItem::getAvailable)
                .map(MenuItemResponse::from)
                .toList();
    }

    /** Owner: full menu including unavailable items. */
    @GetMapping("/{id}/menu/full")
    public List<MenuItemResponse> getFullMenu(@PathVariable Long id) {
        return menuItemRepository.findByRestaurantId(id).stream()
                .map(MenuItemResponse::from)
                .toList();
    }

    /** Owner: update a menu item. */
    @PutMapping("/menu/{itemId}")
    public MenuItemResponse updateMenuItem(@PathVariable Long itemId, @Valid @RequestBody MenuItemRequest request) {
        MenuItem item = findMenuItemOrThrow(itemId);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setPrepTimeMinutes(request.getPrepTimeMinutes());
        item.setImageUrl(request.getImageUrl());
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    /** Owner: toggle available/unavailable (e.g. "sold out today"). */
    @PatchMapping("/menu/{itemId}/toggle")
    public MenuItemResponse toggleAvailability(@PathVariable Long itemId) {
        MenuItem item = findMenuItemOrThrow(itemId);
        item.setAvailable(!item.getAvailable());
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    /** Owner: delete a menu item. */
    @DeleteMapping("/menu/{itemId}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long itemId) {
        menuItemRepository.delete(findMenuItemOrThrow(itemId));
        return ResponseEntity.noContent().build();
    }

    /**
     * Internal endpoint — called by Food Discovery Service (via Feign) to
     * search dishes by name across every restaurant, flattened with
     * restaurant info attached so the caller doesn't need N+1 lookups.
     */
    @GetMapping("/menu/search")
    public List<MenuSearchResultDto> searchMenu(@RequestParam String name) {
        return menuItemRepository.findByNameContainingIgnoreCase(name).stream()
                .filter(MenuItem::getAvailable)
                .map(item -> {
                    Restaurant r = item.getRestaurant();
                    return new MenuSearchResultDto(
                            item.getId(), item.getName(), item.getDescription(), item.getPrice(),
                            item.getCategory().name(), item.getPrepTimeMinutes(), item.getImageUrl(),
                            r.getId(), r.getName(), r.getAddress(), r.getCity(),
                            r.getLatitude(), r.getLongitude(),
                            r.getApprovalStatus().name().equals("ACTIVE")
                    );
                })
                .toList();
    }

    @GetMapping("/health")
    public String health() {
        return "restaurant-service is up";
    }

    private Restaurant findRestaurantOrThrow(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant " + id + " not found"));
    }

    private MenuItem findMenuItemOrThrow(Long itemId) {
        return menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item " + itemId + " not found"));
    }
}
