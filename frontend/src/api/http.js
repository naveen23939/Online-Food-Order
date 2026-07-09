import axios from "axios";

// Everything goes through the API Gateway — never call a microservice port directly.
const GATEWAY_URL = "http://localhost:8080";

const http = axios.create({ baseURL: GATEWAY_URL });

// Attach the JWT to every request. The Gateway's AuthFilter validates it
// and forwards X-User-Id / X-User-Role to whichever service handles the route.
http.interceptors.request.use((config) => {
  const token = localStorage.getItem("dineontime_token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// A 401 anywhere means the token is missing/expired — bounce to login.
http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("dineontime_token");
      localStorage.removeItem("dineontime_user");
      if (window.location.pathname !== "/login") {
        window.location.href = "/login";
      }
    }
    return Promise.reject(error);
  }
);

export default http;
