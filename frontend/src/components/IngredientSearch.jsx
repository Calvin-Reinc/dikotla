import { useEffect, useState } from "react";
import { API_URL } from "../config";

function IngredientSearch({ onSelectIngredient }) {
  const [query, setQuery] = useState("");
  const [debouncedQuery, setDebouncedQuery] = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // 1. Debounce typing by 300ms
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(query.trim());
    }, 300);

    return () => clearTimeout(timer);
  }, [query]);

  // 2. Fetch matching ingredients whenever debouncedQuery changes
  useEffect(() => {
    if (!debouncedQuery) {
      return;
    }

    const controller = new AbortController();

    //Call the backend API to search for ingredients based on the debounced query
    async function searchIngredients() {
      try {
        setLoading(true);
        setError(null);

        const response = await fetch(
          `${API_URL}/api/ingredients?q=${encodeURIComponent(debouncedQuery)}`,
          { signal: controller.signal }
        );

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`);
        }

        const data = await response.json();
        setResults(data);
      } catch (err) {
        if (err.name === "AbortError") return;
        setError("Could not search ingredients. Please try again.");
        setResults([]);
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }
    // Call the search function
    searchIngredients();

    return () => controller.abort();
  }, [debouncedQuery]);

  function handleChange(e) {
    const value = e.target.value;
    setQuery(value);

    // Clear results immediately when input is emptied
    if (!value.trim()) {
      setResults([]);
      setError(null);
      setLoading(false);
    }
  }

  const showEmptyState =
    debouncedQuery.length > 0 && !loading && !error && results.length === 0;

  function handleIngredientSelect(ingredient) {
    onSelectIngredient(ingredient); // Add it to the pantry
    setQuery("");                   // Clear the input
    setDebouncedQuery("");          // Clear the active search
    setResults([]);
    setError(null);
  }


  return (
    <section className="search-section">
      <label htmlFor="ingredient-search" className="search-label">
        Search ingredients in your kitchen
      </label>

      <input
        id="ingredient-search"
        type="search"
        className="search-input"
        placeholder="Try tomato, chicken, garlic..."
        value={query}
        onChange={handleChange}
      />

      {loading && <p className="search-status">Searching...</p>}

      {error && <p className="search-error">{error}</p>}

      {showEmptyState && (
        <p className="search-empty">No ingredients found for "{debouncedQuery}".</p>
      )}

      {!loading && !error && results.length > 0 && (
        <ul className="search-results">
          {results.map((ingredient) => (
            <li key={ingredient.id}>
              <button
                type="button"
                className="search-result-btn"
                onClick={() => handleIngredientSelect(ingredient)}
              >
                <span className="ingredient-name">{ingredient.name}</span>
                <span className="ingredient-category">{ingredient.category}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

export default IngredientSearch;