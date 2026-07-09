import React, { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import Toast from "../../components/common/Toast";
import loginFood from "./login_food.png";
import "./AuthLayout.css";

function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const redirectTo = searchParams.get("redirect"); // e.g. set by RestaurantDetail when a guest tries to order

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const userInfo = await login(email, password);
      if (redirectTo) {
        navigate(redirectTo);
      } else {
        navigate(userInfo.role === "RESTAURANT_OWNER" ? "/owner" : "/");
      }
    } catch (err) {
      setError(err.response?.data?.message || "Invalid email or password.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page" style={{ "--auth-bg": `url(${loginFood})` }}>
      <div 
        className="auth-page__art" 
        style={{ 
          backgroundImage: `linear-gradient(135deg, rgba(36, 28, 21, 0.92) 0%, rgba(36, 28, 21, 0.5) 100%), url(${loginFood})` 
        }}
      >
        <h1>Order ahead.<br />Eat on time.</h1>
        <p>Built on the dabbawale's promise — every order tracked tier by tier, right up to your door.</p>
      </div>

      <div className="auth-page__form-side">
        <form className="auth-form" onSubmit={handleSubmit}>
          <h2>Welcome back</h2>
          <p className="auth-form__subtitle">
            {redirectTo
              ? "Log in to complete your order — your cart is saved."
              : "Log in to track your orders or manage your restaurant."}
          </p>

          <Toast type="error" onDismiss={() => setError(null)}>{error}</Toast>

          <div className="field">
            <label>Email</label>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@example.com" required />
          </div>

          <div className="field">
            <label>Password</label>
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="••••••••" required />
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? "Logging in..." : "Log in"}
          </button>

          <div className="auth-form__divider"><span>or</span></div>

          <Link to="/" className="btn btn-outline auth-form__guest-btn">
            🍽️ Continue browsing as guest
          </Link>

          <p className="auth-form__switch">
            New to DineOnTime? <Link to="/register">Create an account</Link>
          </p>
        </form>
      </div>
    </div>
  );
}

export default Login;
