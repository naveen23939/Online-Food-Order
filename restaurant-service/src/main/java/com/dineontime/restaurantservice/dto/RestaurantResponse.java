package com.dineontime.restaurantservice.dto;

import com.dineontime.restaurantservice.entity.ApprovalStatus;
import com.dineontime.restaurantservice.entity.Restaurant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String city;
    private String phone;
    private String description;
    private Double latitude;
    private Double longitude;
    private ApprovalStatus approvalStatus;
    private List<MenuItemResponse> menuItems; // null in list views, populated in detail view

    public static RestaurantResponse summary(Restaurant r) {
        return new RestaurantResponse(r.getId(), r.getName(), r.getAddress(), r.getCity(), r.getPhone(),
                r.getDescription(), r.getLatitude(), r.getLongitude(), r.getApprovalStatus(), null);
    }

    public static RestaurantResponse detail(Restaurant r) {
        RestaurantResponse dto = summary(r);
        dto.setMenuItems(r.getMenuItems().stream().map(MenuItemResponse::from).toList());
        return dto;
    }
}
