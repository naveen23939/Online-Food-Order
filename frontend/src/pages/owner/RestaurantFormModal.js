import React, { useState } from "react";
import { createRestaurant } from "../../api/restaurantApi";
import Toast from "../../components/common/Toast";

/** Modal used from the Owner Dashboard to register a new restaurant. */
function RestaurantFormModal({ onClose, onCreated }) {
  const [form, setForm] = useState({ name: "", address: "", city: "", phone: "", description: "", latitude: "", longitude: "" });
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const useMyLocation = () => {
    navigator.geolocation?.getCurrentPosition((pos) => {
      setForm((f) => ({ ...f, latitude: pos.coords.latitude, longitude: pos.coords.longitude }));
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSaving(true);
    try {
      const { data } = await createRestaurant({
        ...form,
        latitude: parseFloat(form.latitude),
        longitude: parseFloat(form.longitude),
      });
      onCreated(data);
    } catch (err) {
      setError(err.response?.data?.message || "Could not create restaurant.");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <h2>Register your restaurant</h2>
        <Toast type="error" onDismiss={() => setError(null)}>{error}</Toast>

        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>Restaurant name</label>
            <input value={form.name} onChange={update("name")} required />
          </div>
          <div className="field">
            <label>Address</label>
            <input value={form.address} onChange={update("address")} required />
          </div>
          <div className="field">
            <label>City</label>
            <input value={form.city} onChange={update("city")} required />
          </div>
          <div className="field">
            <label>Phone</label>
            <input value={form.phone} onChange={update("phone")} />
          </div>
          <div className="field">
            <label>Description</label>
            <textarea rows={2} value={form.description} onChange={update("description")} />
          </div>

          <div className="field">
            <label>Location (lat, lng) <button type="button" onClick={useMyLocation} style={{ marginLeft: 8, fontSize: 12, background: "none", border: "none", color: "var(--color-turmeric-dark)", cursor: "pointer", textDecoration: "underline" }}>use my location</button></label>
            <div style={{ display: "flex", gap: 8 }}>
              <input placeholder="Latitude" value={form.latitude} onChange={update("latitude")} required />
              <input placeholder="Longitude" value={form.longitude} onChange={update("longitude")} required />
            </div>
          </div>

          <div className="modal-card__actions">
            <button type="button" className="btn btn-outline" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? "Saving..." : "Create restaurant"}</button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default RestaurantFormModal;
