import React from "react";
import "./EmptyState.css";

/** An empty screen is an invitation to act, not a dead end — always paired with a next step. */
function EmptyState({ icon = "🍽️", title, subtitle, action }) {
  return (
    <div className="empty-state">
      <div className="empty-state__icon">{icon}</div>
      <h3>{title}</h3>
      {subtitle && <p>{subtitle}</p>}
      {action}
    </div>
  );
}

export default EmptyState;
