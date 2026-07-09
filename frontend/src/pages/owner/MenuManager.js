import React, { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { getRestaurant, getFullMenu, toggleMenuItem, deleteMenuItem } from "../../api/restaurantApi";
import EmptyState from "../../components/common/EmptyState";
import MenuItemFormModal from "./MenuItemFormModal";
import "./Owner.css";

function MenuManager() {
  const { id } = useParams();
  const [restaurant, setRestaurant] = useState(null);
  const [menu, setMenu] = useState([]);
  const [modalItem, setModalItem] = useState(undefined); // undefined = closed, null = add, object = edit

  const load = () => {
    getRestaurant(id).then((res) => setRestaurant(res.data));
    getFullMenu(id).then((res) => setMenu(res.data));
  };

  useEffect(load, [id]);

  const handleToggle = async (itemId) => {
    await toggleMenuItem(itemId);
    load();
  };

  const handleDelete = async (itemId) => {
    if (!window.confirm("Remove this dish from the menu?")) return;
    await deleteMenuItem(itemId);
    load();
  };

  return (
    <div className="owner-page container">
      <p style={{ marginBottom: 8 }}><Link to="/owner">← My Restaurants</Link></p>

      <div className="menu-manager__header">
        <div>
          <h1>{restaurant?.name || "Menu"}</h1>
        </div>
        <button className="btn btn-primary" onClick={() => setModalItem(null)}>+ Add dish</button>
      </div>

      {menu.length === 0 ? (
        <EmptyState
          title="No dishes yet"
          subtitle="Add your first dish so customers can find and order it."
          action={<button className="btn btn-primary" onClick={() => setModalItem(null)}>+ Add dish</button>}
        />
      ) : (
        menu.map((item) => (
          <div key={item.id} className={`card menu-item-row ${!item.available ? "menu-item-row--unavailable" : ""}`}>
            <div className="menu-item-row__info">
              <h4>{item.name}</h4>
              <p>{item.category.replace("_", " ")} · <span className="price">₹{Number(item.price).toFixed(2)}</span> {!item.available && "· Unavailable"}</p>
            </div>
            <div className="menu-item-row__actions">
              <button className="icon-btn" title="Edit" onClick={() => setModalItem(item)}>✎</button>
              <button className="icon-btn" title={item.available ? "Mark unavailable" : "Mark available"} onClick={() => handleToggle(item.id)}>
                {item.available ? "⏸" : "▶"}
              </button>
              <button className="icon-btn" title="Delete" onClick={() => handleDelete(item.id)}>🗑</button>
            </div>
          </div>
        ))
      )}

      {modalItem !== undefined && (
        <MenuItemFormModal
          restaurantId={id}
          item={modalItem}
          onClose={() => setModalItem(undefined)}
          onSaved={() => { setModalItem(undefined); load(); }}
        />
      )}
    </div>
  );
}

export default MenuManager;
