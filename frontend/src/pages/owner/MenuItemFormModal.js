import React, { useState } from "react";
import { addMenuItem, updateMenuItem } from "../../api/restaurantApi";
import Toast from "../../components/common/Toast";

const CATEGORIES = ["STARTER", "MAIN_COURSE", "DESSERT", "BEVERAGE", "BIRYANI", "SOUTH_INDIAN", "NORTH_INDIAN", "CHINESE", "FAST_FOOD"];

/** Add or edit a menu item. Pass `item` to edit, omit it to create. */
function MenuItemFormModal({ restaurantId, item, onClose, onSaved }) {
  const [form, setForm] = useState({
    name: item?.name || "",
    description: item?.description || "",
    price: item?.price || "",
    category: item?.category || "MAIN_COURSE",
    prepTimeMinutes: item?.prepTimeMinutes || "",
  });
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSaving(true);
    const payload = {
      ...form,
      price: parseFloat(form.price),
      prepTimeMinutes: form.prepTimeMinutes ? parseInt(form.prepTimeMinutes, 10) : null,
      available: item?.available ?? true,
    };
    try {
      const response = item
        ? await updateMenuItem(item.id, payload)
        : await addMenuItem(restaurantId, payload);
      onSaved(response.data);
    } catch (err) {
      setError(err.response?.data?.message || "Could not save menu item.");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <h2>{item ? "Edit dish" : "Add a new dish"}</h2>
        <Toast type="error" onDismiss={() => setError(null)}>{error}</Toast>

        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>Dish name</label>
            <input value={form.name} onChange={update("name")} required />
          </div>
          <div className="field">
            <label>Description</label>
            <textarea rows={2} value={form.description} onChange={update("description")} />
          </div>
          <div className="field">
            <label>Category</label>
            <select value={form.category} onChange={update("category")}>
              {CATEGORIES.map((c) => <option key={c} value={c}>{c.replace("_", " ")}</option>)}
            </select>
          </div>
          <div style={{ display: "flex", gap: 12 }}>
            <div className="field" style={{ flex: 1 }}>
              <label>Price (₹)</label>
              <input type="number" step="0.01" min="0.01" value={form.price} onChange={update("price")} required />
            </div>
            <div className="field" style={{ flex: 1 }}>
              <label>Prep time (min)</label>
              <input type="number" min="1" value={form.prepTimeMinutes} onChange={update("prepTimeMinutes")} />
            </div>
          </div>

          <div className="modal-card__actions">
            <button type="button" className="btn btn-outline" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? "Saving..." : "Save dish"}</button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default MenuItemFormModal;
