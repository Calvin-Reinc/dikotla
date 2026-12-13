function PantryBasket({ items, onRemove, onClear }) {
  if (items.length === 0) return null;

  return (
    <section className="pantry-section">
      <div className="pantry-header">
        <h2>Your Pantry ({items.length})</h2>
        <button
          type="button"
          className="clear-pantry-btn"
          onClick={onClear}
        >
          Clear all
        </button>
      </div>

      <ul className="pantry-list">
        {items.map((item) => (
          <li key={item.id} className="pantry-item">
            <span className="pantry-item-name">{item.name}</span>
            <button
              type="button"
              className="remove-item-btn"
              aria-label={`Remove ${item.name}`}
              onClick={() => onRemove(item.id)}
            >
              ×
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}

export default PantryBasket;