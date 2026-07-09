import React, { useEffect, useRef, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { getOrder } from "../../api/orderApi";
import { getRazorpayConfig, confirmPayment } from "../../api/paymentApi";
import { useAuth } from "../../context/AuthContext";
import TiffinTracker from "../../components/common/TiffinTracker";
import { STATUS_META } from "../../components/common/statusMeta";
import Toast from "../../components/common/Toast";
import "./Checkout.css";

function Checkout() {
  const { id } = useParams();
  const { user } = useAuth();
  const [order, setOrder] = useState(null);
  const [paying, setPaying] = useState(false);
  const [error, setError] = useState(null);
  const intervalRef = useRef(null);

  const fetchOrder = () => {
    getOrder(id).then((res) => setOrder(res.data)).catch(() => {});
  };

  useEffect(() => {
    fetchOrder();
    intervalRef.current = setInterval(fetchOrder, 2000);
    return () => clearInterval(intervalRef.current);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const handlePayNow = async () => {
    setError(null);
    setPaying(true);
    try {
      const { data: config } = await getRazorpayConfig();

      const options = {
        key: config.keyId,
        amount: Math.round(order.amount * 100),
        currency: "INR",
        name: "DineOnTime",
        description: order.item,
        order_id: order.razorpayOrderId,
        handler: async (response) => {
          try {
            await confirmPayment({
              orderId: order.id,
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
            });
            fetchOrder();
          } catch {
            setError("Payment confirmation failed. If money was deducted, it will be refunded — contact support.");
          } finally {
            setPaying(false);
          }
        },
        modal: {
          ondismiss: () => setPaying(false),
        },
        prefill: { name: user?.name, email: user?.email },
        theme: { color: "#E3A11F" },
      };

      const rzp = new window.Razorpay(options);
      rzp.open();
    } catch (err) {
      setError("Could not start payment. Please try again.");
      setPaying(false);
    }
  };

  if (!order) {
    return <div className="container" style={{ padding: "48px 0" }}>Loading order...</div>;
  }

  const meta = STATUS_META[order.status] || { label: order.status, color: "var(--color-ink-soft)" };
  const canPay = order.status === "AWAITING_PAYMENT" && order.razorpayOrderId;

  return (
    <div className="checkout-page container">
      <Toast type="error" onDismiss={() => setError(null)}>{error}</Toast>

      <div className="card checkout-card">
        <TiffinTracker status={order.status} />

        <div className="checkout-card__details">
          <h2>Order #{order.id}</h2>
          <div className="checkout-card__row"><span>Item</span><span>{order.item}</span></div>
          <div className="checkout-card__row"><span>Amount</span><span className="price">₹{Number(order.amount).toFixed(2)}</span></div>

          <div className="checkout-card__status-badge">
            <span className="badge" style={{ background: "rgba(0,0,0,0.05)", color: meta.color }}>{meta.label}</span>
          </div>

          {canPay && (
            <button className="btn btn-primary checkout-card__pay" onClick={handlePayNow} disabled={paying}>
              {paying ? "Opening Razorpay..." : `Pay ₹${Number(order.amount).toFixed(2)} now`}
            </button>
          )}

          {order.status === "PLACED" && (
            <p style={{ fontSize: "13px", color: "var(--color-ink-soft)" }}>Setting up your payment...</p>
          )}
        </div>
      </div>

      <p className="checkout-note">
        <Link to="/orders">← Back to all my orders</Link>
      </p>
    </div>
  );
}

export default Checkout;
