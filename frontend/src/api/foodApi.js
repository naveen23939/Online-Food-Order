import http from "./http";

export const searchFood = (name, lat, lng) =>
  http.get("/api/food/search", { params: { name, lat, lng } });

export const nearbyRestaurants = (lat, lng, radius = 15) =>
  http.get("/api/food/nearby", { params: { lat, lng, radius } });

export const restaurantDetail = (id) => http.get(`/api/food/restaurants/${id}`);
