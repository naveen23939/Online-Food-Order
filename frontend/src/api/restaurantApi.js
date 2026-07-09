import http from "./http";

export const createRestaurant = (payload) => http.post("/api/restaurants", payload);
export const myRestaurants = () => http.get("/api/restaurants/my");
export const getRestaurant = (id) => http.get(`/api/restaurants/${id}`);
export const updateRestaurant = (id, payload) => http.put(`/api/restaurants/${id}`, payload);
export const getFullMenu = (id) => http.get(`/api/restaurants/${id}/menu/full`);

export const addMenuItem = (restaurantId, payload) => http.post(`/api/restaurants/${restaurantId}/menu`, payload);
export const updateMenuItem = (itemId, payload) => http.put(`/api/restaurants/menu/${itemId}`, payload);
export const toggleMenuItem = (itemId) => http.patch(`/api/restaurants/menu/${itemId}/toggle`);
export const deleteMenuItem = (itemId) => http.delete(`/api/restaurants/menu/${itemId}`);
