import React from "react";
import "./Toast.css";

/** Minimal inline banner for success/error feedback — used across pages instead of browser alert(). */
function Toast({ type = "error", children, onDismiss }) {
  if (!children) return null;
  return (
    <div className={`toast toast--${type}`}>
      <span>{children}</span>
      {onDismiss && (
        <button className="toast__dismiss" onClick={onDismiss} aria-label="Dismiss">×</button>
      )}
    </div>
  );
}

export default Toast;
