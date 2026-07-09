import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { searchFood, nearbyRestaurants } from "../../api/foodApi";
import EmptyState from "../../components/common/EmptyState";
import saravanaBhavanImg from "./images/saravana_bhavan.png";
import ponnusamyImg from "./images/ponnusamy.png";
import anjapparImg from "./images/anjappar.png";
import dominosImg from "./images/dominos.png";
import "./Discover.css";

const getRestaurantImage = (name) => {
  const n = name.toLowerCase();
  if (n.includes("saravana")) return saravanaBhavanImg;
  if (n.includes("ponnusamy")) return ponnusamyImg;
  if (n.includes("anjappar")) return anjapparImg;
  if (n.includes("domino")) return dominosImg;
  if (n.includes("kfc")) return "https://images.unsplash.com/photo-1513639776629-7b61b0ac49cb?q=80&w=600&auto=format&fit=crop";
  if (n.includes("mcdonald")) return "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=600&auto=format&fit=crop";
  if (n.includes("burger king")) return "https://images.unsplash.com/photo-1571091718767-18b5b1457add?q=80&w=600&auto=format&fit=crop";
  return "https://images.unsplash.com/photo-1504674900247-0877df9cc836?q=80&w=600&auto=format&fit=crop";
};

// Default to Chennai if geolocation is denied/unavailable — swap for your own city while testing.
const DEFAULT_LOCATION = { lat: 13.0827, lng: 80.2707 };

function Discover() {
  const navigate = useNavigate();
  const [location, setLocation] = useState(DEFAULT_LOCATION);
  const [locationSource, setLocationSource] = useState("default");
  const [query, setQuery] = useState("");
  const [searchResults, setSearchResults] = useState(null); // null = no search performed yet
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          setLocation({ lat: pos.coords.latitude, lng: pos.coords.longitude });
          setLocationSource("device");
        },
        () => setLocationSource("default"),
        { timeout: 4000 }
      );
    }
  }, []);

  useEffect(() => {
    nearbyRestaurants(location.lat, location.lng, 25)
      .then((res) => setRestaurants(res.data))
      .catch(() => setRestaurants([]));
  }, [location]);

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!query.trim()) {
      setSearchResults(null);
      return;
    }
    setLoading(true);
    try {
      const { data } = await searchFood(query.trim(), location.lat, location.lng);
      setSearchResults(data.results);
    } catch {
      setSearchResults([]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <section className="discover-hero">
        <div className="container">
          <h1>What are you craving today?</h1>
          <p>Search any dish or restaurant nearby — every order tracked tier by tier, right to your door.</p>

          <form className="discover-search" onSubmit={handleSearch}>
            <input
              placeholder="Try “biryani”, “dosa”, or a restaurant name..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
            <button type="submit" className="btn btn-primary">Search</button>
          </form>

          <p className="discover-location">
            Showing results near {locationSource === "device" ? "your current location" : "Chennai (default)"}.
          </p>
        </div>
      </section>

      {searchResults !== null && (
        <section className="discover-section container">
          <div className="discover-section__header">
            <h2>Search results</h2>
            <span>{searchResults.length} dish{searchResults.length === 1 ? "" : "es"} found</span>
          </div>

          {loading ? (
            <p>Searching...</p>
          ) : searchResults.length === 0 ? (
            <EmptyState
              title="No dishes matched that search"
              subtitle="Try a different dish name, or browse nearby restaurants below."
            />
          ) : (
            <div className="dish-grid">
              {searchResults.map((dish) => (
                <div
                  key={dish.menuItemId}
                  className="card dish-card"
                  onClick={() => navigate(`/restaurants/${dish.restaurantId}`)}
                >
                  <div className="dish-card__row">
                    <h4>{dish.dishName}</h4>
                    <span className="restaurant-card__distance">{dish.distanceKm} km</span>
                  </div>
                  <p className="dish-card__restaurant">from {dish.restaurantName}</p>
                  <div className="dish-card__footer">
                    <span className="price">₹{Number(dish.price).toFixed(2)}</span>
                    <span className="btn btn-outline" style={{ padding: "8px 16px", fontSize: "13px" }}>View menu</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      )}

      <section className="discover-section container">
        <div className="discover-section__header">
          <h2>Restaurants near you</h2>
          <span>{restaurants.length} found</span>
        </div>

        {restaurants.length === 0 ? (
          <EmptyState
            icon="🏪"
            title="No restaurants nearby yet"
            subtitle="Once restaurant owners register nearby, they'll show up here."
          />
        ) : (
          <div className="restaurant-grid">
            {restaurants.map((r) => (
              <div key={r.id} className="card restaurant-card" onClick={() => navigate(`/restaurants/${r.id}`)}>
                <div className="restaurant-card__image-wrapper">
                  <img src={getRestaurantImage(r.name)} className="restaurant-card__image" alt={r.name} />
                </div>
                <div className="restaurant-card__info">
                  <div className="restaurant-card__top">
                    <div>
                      <h3>{r.name}</h3>
                      <p className="restaurant-card__meta">{r.city}</p>
                    </div>
                  </div>
                  <p className="restaurant-card__meta">{r.address}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

export default Discover;
