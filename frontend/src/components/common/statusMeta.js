// Shared status -> label/color mapping used by both the order-detail page and the orders list.
export const STATUS_META = {
  PLACED: { label: "Placed", color: "var(--color-ink-soft)" },
  AWAITING_PAYMENT: { label: "Awaiting Payment", color: "var(--color-turmeric-dark)" },
  PAYMENT_PROCESSING: { label: "Awaiting Payment", color: "var(--color-turmeric-dark)" },
  KITCHEN_PREP: { label: "In the Kitchen", color: "var(--color-turmeric-dark)" },
  OUT_FOR_DELIVERY: { label: "Out for Delivery", color: "#8E5FB0" },
  DELIVERED: { label: "Delivered", color: "var(--color-curry)" },
  CANCELLED: { label: "Cancelled", color: "var(--color-chili)" },
};
