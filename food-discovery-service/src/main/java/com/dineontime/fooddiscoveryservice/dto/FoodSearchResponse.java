package com.dineontime.fooddiscoveryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodSearchResponse {
    private String searchTerm;
    private int totalResults;
    private String message;
    private List<FoodSearchResult> results;
}
