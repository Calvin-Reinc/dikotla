import { useEffect, useState } from "react";
import { API_URL } from "./config";
import IngredientSearch from "./components/IngredientSearch";
import "./App.css";

function App() {
  const [status, setStatus] = useState(null);
  const [healthLoading, setHealthLoading] = useState(true);
  const [healthError, setHealthError] = useState(null);
  const [lastSelected, setLastSelected] = useState(null);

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

  function handleSelectIngredient(ingredient) {
    setLastSelected(ingredient);
  }

  return (
    <main className="app-container">
      <header className="app-header">
        <h1>Dikotla</h1>
        <p>Find recipes from what you already have in your kitchen.</p>
      </header>

      <IngredientSearch onSelectIngredient={handleSelectIngredient} />

      {lastSelected && (
        <p className="selected-preview">
          Selected: <strong>{lastSelected.name}</strong> ({lastSelected.category})
        </p>
      )}
    </main>
  );
}

export default App;