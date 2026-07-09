import http from "./http";

export const getRazorpayConfig = () => http.get("/api/payments/config");
export const confirmPayment = (payload) => http.post("/api/payments/confirm", payload);
