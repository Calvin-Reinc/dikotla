import { useEffect, useState } from "react";
import { API_URL } from "./config";
import IngredientSearch from "./components/IngredientSearch";
import PantryBasket from "./components/PantryBasket";
import "./App.css";

const PANTRY_STORAGE_KEY = "dikotla_pantry";

function App() {

  // Lazy initializer reads localStorage once on initial mount
  const [pantry, setPantry] = useState(() => {
    try {
      const saved = localStorage.getItem(PANTRY_STORAGE_KEY);
      if (!saved) return [];
      const parsed = JSON.parse(saved);
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  });

  // Check backend health once on mount
  useEffect(() => {
    const controller = new AbortController();

    async function checkHealth() {
      try {
        setHealthLoading(true);
        setHealthError(null);

        const response = await fetch(`${API_URL}/api/health`, {
          signal: controller.signal,
        });

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`);
        }

        const data = await response.json();
        setStatus(data.status);
      } catch (err) {
        if (err.name === "AbortError") return;
        setHealthError("Unable to reach backend API");
      } finally {
        if (!controller.signal.aborted) {
          setHealthLoading(false);
        }
      }
    }

    checkHealth();

    return () => controller.abort();
  }, []);

  // Persist pantry changes to localStorage whenever pantry updates
  useEffect(() => {
    try {
      localStorage.setItem(PANTRY_STORAGE_KEY, JSON.stringify(pantry));
    } catch {
      // Ignore storage errors in restricted browsing modes
    }
  }, [pantry]);

  function handleAddIngredient(ingredient) {
    setPantry((prev) => {
      if (prev.some((item) => item.id === ingredient.id)) {
        return prev; // Prevent duplicates
      }
      return [...prev, ingredient];
    });
  }

  function handleRemoveIngredient(ingredientId) {
    setPantry((prev) => prev.filter((item) => item.id !== ingredientId));
  }

  function handleClearPantry() {
    setPantry([]);
  }

  return (
    <main className="app-container">
      <header className="app-header">
        <h1>Dikotla</h1>
        <p>Find recipes from what you already have in your kitchen.</p>
      </header>

      <div className="workspace-grid">
        <IngredientSearch onSelectIngredient={handleAddIngredient} />
        <PantryBasket
          items={pantry}
          onRemove={handleRemoveIngredient}
          onClear={handleClearPantry}
        />
      </div>
    </main>
  );
}

export default App;