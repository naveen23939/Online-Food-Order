import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { myRestaurants } from "../../api/restaurantApi";
import EmptyState from "../../components/common/EmptyState";
import RestaurantFormModal from "./RestaurantFormModal";
import "./Owner.css";

function OwnerDashboard() {
  const navigate = useNavigate();
  const [restaurants, setRestaurants] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [loading, setLoading] = useState(true);

  const load = () => {
    myRestaurants().then((res) => setRestaurants(res.data)).finally(() => setLoading(false));
  };

  useEffect(load, []);

  return (
    <div className="owner-page container">
      <div className="owner-page__header">
        <h1>My Restaurants</h1>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Add restaurant</button>
      </div>

      {loading ? (
        <p>Loading...</p>
      ) : restaurants.length === 0 ? (
        <EmptyState
          icon="🏪"
          title="You haven't registered a restaurant yet"
          subtitle="Add your restaurant to start building your menu and receiving orders."
          action={<button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Add restaurant</button>}
        />
      ) : (
        <div className="owner-restaurant-grid">
          {restaurants.map((r) => (
            <div key={r.id} className="card owner-restaurant-card" onClick={() => navigate(`/owner/restaurants/${r.id}/menu`)}>
              <h3>{r.name}</h3>
              <p>{r.address}, {r.city}</p>
            </div>
          ))}
        </div>
      )}

      {showModal && (
        <RestaurantFormModal
          onClose={() => setShowModal(false)}
          onCreated={(r) => {
            setShowModal(false);
            navigate(`/owner/restaurants/${r.id}/menu`);
          }}
        />
      )}
    </div>
  );
}

export default OwnerDashboard;
