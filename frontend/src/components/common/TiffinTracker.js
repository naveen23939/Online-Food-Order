import React from "react";
import "./TiffinTracker.css";

/**
 * DineOnTime's signature visual: the order status rendered as a 4-tier
 * dabbawala tiffin carrier. Each tier is one stage of the order lifecycle;
 * tiers fill in turmeric-gold as the order progresses instead of a plain
 * progress bar, and the whole carrier turns chili-red if cancelled.
 */
const STAGES = ["PLACED", "AWAITING_PAYMENT", "KITCHEN_PREP", "OUT_FOR_DELIVERY", "DELIVERED"];

const STAGE_LABELS = {
  PLACED: "Order placed",
  AWAITING_PAYMENT: "Awaiting payment",
  PAYMENT_PROCESSING: "Awaiting payment",
  KITCHEN_PREP: "In the kitchen",
  OUT_FOR_DELIVERY: "Out for delivery",
  DELIVERED: "Delivered",
  CANCELLED: "Cancelled",
};

function TiffinTracker({ status }) {
  const cancelled = status === "CANCELLED";
  const currentIndex = cancelled ? -1 : STAGES.indexOf(status === "PAYMENT_PROCESSING" ? "AWAITING_PAYMENT" : status);

  return (
    <div className={`tiffin-tracker ${cancelled ? "tiffin-tracker--cancelled" : ""}`}>
      <div className="tiffin-tracker__handle" />
      <div className="tiffin-tracker__stack">
        {STAGES.slice().reverse().map((stage, reversedIdx) => {
          const idx = STAGES.length - 1 - reversedIdx;
          const filled = !cancelled && idx <= currentIndex;
          const isCurrent = !cancelled && idx === currentIndex;
          return (
            <div
              key={stage}
              className={`tiffin-tracker__tier ${filled ? "tiffin-tracker__tier--filled" : ""} ${isCurrent ? "tiffin-tracker__tier--current" : ""}`}
            >
              <span className="tiffin-tracker__dot" />
            </div>
          );
        })}
      </div>
      <p className="tiffin-tracker__label">{STAGE_LABELS[status] || status}</p>
    </div>
  );
}

export default TiffinTracker;
