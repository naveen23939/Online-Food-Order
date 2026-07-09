import React from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

/** Gates a route behind login, and optionally behind a specific role. */
function ProtectedRoute({ children, role }) {
  const { user } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (role && user.role !== role) {
    // Send them to their own home instead of the route they were denied
    // (which would otherwise redirect right back here for the wrong role).
    return <Navigate to={user.role === "RESTAURANT_OWNER" ? "/owner" : "/"} replace />;
  }
  return children;
}

export default ProtectedRoute;
