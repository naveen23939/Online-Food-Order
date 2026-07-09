import React from "react";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import NavBar from "./components/layout/NavBar";
import ProtectedRoute from "./components/layout/ProtectedRoute";

import Login from "./pages/auth/Login";
import Register from "./pages/auth/Register";
import Discover from "./pages/customer/Discover";
import RestaurantDetail from "./pages/customer/RestaurantDetail";
import Checkout from "./pages/customer/Checkout";
import MyOrders from "./pages/customer/MyOrders";
import OwnerDashboard from "./pages/owner/OwnerDashboard";
import MenuManager from "./pages/owner/MenuManager";

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <NavBar />
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* Customer side — Discover and restaurant browsing are public (guest access);
              placing an order and viewing order history still require login. */}
          <Route path="/" element={<Discover />} />
          <Route path="/restaurants/:id" element={<RestaurantDetail />} />
          <Route path="/checkout/:id" element={<ProtectedRoute role="CUSTOMER"><Checkout /></ProtectedRoute>} />
          <Route path="/orders" element={<ProtectedRoute role="CUSTOMER"><MyOrders /></ProtectedRoute>} />

          {/* Restaurant owner side */}
          <Route path="/owner" element={<ProtectedRoute role="RESTAURANT_OWNER"><OwnerDashboard /></ProtectedRoute>} />
          <Route path="/owner/restaurants/:id/menu" element={<ProtectedRoute role="RESTAURANT_OWNER"><MenuManager /></ProtectedRoute>} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
