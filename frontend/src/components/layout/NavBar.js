import React from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import "./NavBar.css";

function NavBar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <header className="navbar">
      <div className="container navbar__inner">
        <Link to="/" className="navbar__brand">
          <span className="navbar__brand-mark">DineOnTime</span>
        </Link>

        <nav className="navbar__links">
          {user?.role === "RESTAURANT_OWNER" ? (
            <Link to="/owner">My Restaurants</Link>
          ) : (
            <>
              <Link to="/">Discover</Link>
              {user && <Link to="/orders">My Orders</Link>}
            </>
          )}
        </nav>

        <div className="navbar__auth">
          {user ? (
            <>
              <span className="navbar__user">Hi, {user.name.split(" ")[0]}</span>
              <button className="btn btn-outline" onClick={handleLogout}>Log out</button>
            </>
          ) : (
            <>
              <span className="navbar__guest-badge">Browsing as guest</span>
              <Link to="/login" className="btn btn-outline">Log in</Link>
              <Link to="/register" className="btn btn-primary">Sign up</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}

export default NavBar;
