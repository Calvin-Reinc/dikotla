function PantryBasket({ items, onRemove, onClear }) {
  return (
    <section className="pantry-section">
      <div className="pantry-header">
        <h2>Your Pantry ({items.length})</h2>
        {items.length > 0 && (
          <button
            type="button"
            className="clear-pantry-btn"
            onClick={onClear}
          >
            Clear all
          </button>
        )}
      </div>

      {items.length === 0 ? (
        <p className="pantry-empty">
          Your pantry is empty. Search and click ingredients to add what you have at home.
        </p>
      ) : (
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
      )}
    </section>
  );
}

export default PantryBasket;