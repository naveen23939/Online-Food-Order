import React, { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { myOrders } from "../../api/orderApi";
import TiffinTracker from "../../components/common/TiffinTracker";
import EmptyState from "../../components/common/EmptyState";
import "./MyOrders.css";

function MyOrders() {
  const navigate = useNavigate();
  const [orders, setOrders] = useState([]);
  const intervalRef = useRef(null);

  const fetchOrders = () => {
    myOrders().then((res) => setOrders([...res.data].sort((a, b) => b.id - a.id))).catch(() => {});
  };

  useEffect(() => {
    fetchOrders();
    intervalRef.current = setInterval(fetchOrders, 2000);
    return () => clearInterval(intervalRef.current);
  }, []);

  return (
    <div className="orders-page container">
      <h1>My Orders</h1>

      {orders.length === 0 ? (
        <EmptyState
          title="No orders yet"
          subtitle="Head back to Discover to find something to eat."
          action={<button className="btn btn-primary" onClick={() => navigate("/")}>Discover food</button>}
        />
      ) : (
        orders.map((order) => (
          <div key={order.id} className="card order-row" onClick={() => navigate(`/checkout/${order.id}`)}>
            <TiffinTracker status={order.status} />
            <div className="order-row__info">
              <h4>Order #{order.id} — {order.item}</h4>
              <p className="price">₹{Number(order.amount).toFixed(2)}</p>
            </div>
          </div>
        ))
      )}
    </div>
  );
}

export default MyOrders;
