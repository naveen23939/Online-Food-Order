import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { restaurantDetail } from "../../api/foodApi";
import { createOrder } from "../../api/orderApi";
import { useAuth } from "../../context/AuthContext";
import Toast from "../../components/common/Toast";
import saravanaBhavanImg from "./images/saravana_bhavan.png";
import ponnusamyImg from "./images/ponnusamy.png";
import anjapparImg from "./images/anjappar.png";
import dominosImg from "./images/dominos.png";
import "./RestaurantDetail.css";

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

function RestaurantDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [restaurant, setRestaurant] = useState(null);
  const [quantities, setQuantities] = useState({});
  const [placingId, setPlacingId] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    restaurantDetail(id).then((res) => setRestaurant(res.data)).catch(() => setRestaurant(null));
  }, [id]);

  const setQty = (itemId, delta) => {
    setQuantities((prev) => ({ ...prev, [itemId]: Math.max(1, (prev[itemId] || 1) + delta) }));
  };

  const handleOrder = async (item) => {
    setError(null);

    // Guests can browse the full menu freely — login is only required at
    // the moment of actually placing an order, with a redirect back here.
    if (!user) {
      navigate(`/login?redirect=${encodeURIComponent(`/restaurants/${id}`)}`);
      return;
    }

    setPlacingId(item.id);
    const qty = quantities[item.id] || 1;
    try {
      const { data } = await createOrder({
        customerName: user.name,
        item: qty > 1 ? `${qty}x ${item.name}` : item.name,
        amount: (item.price * qty).toFixed(2),
      });
      navigate(`/checkout/${data.id}`);
    } catch (err) {
      setError(err.response?.data?.message || "Could not place order. Please try again.");
    } finally {
      setPlacingId(null);
    }
  };

  if (!restaurant) {
    return <div className="container" style={{ padding: "48px 0" }}>Loading restaurant...</div>;
  }

  return (
    <div>
      <section 
        className="restaurant-header"
        style={{
          backgroundImage: `linear-gradient(180deg, rgba(36, 28, 21, 0.6) 0%, rgba(36, 28, 21, 0.85) 100%), url(${getRestaurantImage(restaurant.name)})`
        }}
      >
        <div className="container">
          <h1>{restaurant.name}</h1>
          <p>{restaurant.address}, {restaurant.city}</p>
        </div>
      </section>

      <section className="menu-section container">
        <h2>Menu</h2>
        <Toast type="error" onDismiss={() => setError(null)}>{error}</Toast>

        <div className="menu-list">
          {(restaurant.menuItems || []).filter((i) => i.available).map((item) => (
            <div key={item.id} className="card menu-row">
              <div className="menu-row__info">
                <h4>{item.name}</h4>
                <p>{item.description || item.category}</p>
              </div>
              <div className="menu-row__action">
                <span className="price">₹{Number(item.price).toFixed(2)}</span>
                <div className="qty-stepper">
                  <button type="button" onClick={() => setQty(item.id, -1)}>−</button>
                  <span>{quantities[item.id] || 1}</span>
                  <button type="button" onClick={() => setQty(item.id, 1)}>+</button>
                </div>
                <button
                  className="btn btn-primary"
                  disabled={placingId === item.id}
                  onClick={() => handleOrder(item)}
                >
                  {placingId === item.id ? "Placing..." : user ? "Order" : "Log in to order"}
                </button>
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

export default RestaurantDetail;
