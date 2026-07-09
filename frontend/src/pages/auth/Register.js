import React, { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import Toast from "../../components/common/Toast";
import registerFood from "./register_food.png";
import "./AuthLayout.css";

function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const redirectTo = searchParams.get("redirect");
  const [role, setRole] = useState("CUSTOMER");
  const [form, setForm] = useState({ name: "", email: "", phone: "", password: "" });
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const userInfo = await register({ ...form, role });
      if (redirectTo) {
        navigate(redirectTo);
      } else {
        navigate(userInfo.role === "RESTAURANT_OWNER" ? "/owner" : "/");
      }
    } catch (err) {
      setError(err.response?.data?.message || "Could not create account.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page" style={{ "--auth-bg": `url(${registerFood})` }}>
      <div 
        className="auth-page__art" 
        style={{ 
          backgroundImage: `linear-gradient(135deg, rgba(36, 28, 21, 0.92) 0%, rgba(36, 28, 21, 0.5) 100%), url(${registerFood})` 
        }}
      >
        <h1>Two sides,<br />one carrier.</h1>
        <p>Customers discover and order. Restaurant owners manage the menu that gets stacked into it.</p>
      </div>

      <div className="auth-page__form-side">
        <form className="auth-form" onSubmit={handleSubmit}>
          <h2>Create your account</h2>
          <p className="auth-form__subtitle">Tell us which side of the counter you're on.</p>

          <div className="auth-form__role-toggle">
            <button
              type="button"
              className={`auth-form__role-btn ${role === "CUSTOMER" ? "auth-form__role-btn--active" : ""}`}
              onClick={() => setRole("CUSTOMER")}
            >
              🍽️ I'm a customer
            </button>
            <button
              type="button"
              className={`auth-form__role-btn ${role === "RESTAURANT_OWNER" ? "auth-form__role-btn--active" : ""}`}
              onClick={() => setRole("RESTAURANT_OWNER")}
            >
              🏪 I run a restaurant
            </button>
          </div>

          <Toast type="error" onDismiss={() => setError(null)}>{error}</Toast>

          <div className="field">
            <label>Full name</label>
            <input value={form.name} onChange={update("name")} placeholder="Naveenkumar" required />
          </div>
          <div className="field">
            <label>Email</label>
            <input type="email" value={form.email} onChange={update("email")} placeholder="you@example.com" required />
          </div>
          <div className="field">
            <label>Phone</label>
            <input value={form.phone} onChange={update("phone")} placeholder="98765 43210" />
          </div>
          <div className="field">
            <label>Password</label>
            <input type="password" value={form.password} onChange={update("password")} placeholder="At least 6 characters" required minLength={6} />
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? "Creating account..." : "Create account"}
          </button>

          <div className="auth-form__divider"><span>or</span></div>

          <Link to="/" className="btn btn-outline auth-form__guest-btn">
            🍽️ Continue browsing as guest
          </Link>

          <p className="auth-form__switch">
            Already have an account? <Link to="/login">Log in</Link>
          </p>
        </form>
      </div>
    </div>
  );
}

export default Register;
