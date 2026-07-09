import http from "./http";

export const createOrder = (payload) => http.post("/api/orders", payload);
export const myOrders = () => http.get("/api/orders/my");
export const getOrder = (id) => http.get(`/api/orders/${id}`);
