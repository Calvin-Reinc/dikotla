import { useEffect, useState } from "react";
import { Link, Route, Routes } from "react-router-dom";
import { API_URL } from "./config";
import IngredientSearch from "./components/IngredientSearch";
import PantryBasket from "./components/PantryBasket";
import RecipeGrid from "./components/RecipeGrid";
import RecipeDetail from "./components/RecipeDetail";
import StatusBanner from "./components/StatusBanner";
import "./App.css";

const PANTRY_STORAGE_KEY = "dikotla_pantry";

function App() {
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

  const [recipes, setRecipes] = useState([]);
  const [recipesLoading, setRecipesLoading] = useState(false);
  const [recipesError, setRecipesError] = useState(null);
  const [hasSearchedRecipes, setHasSearchedRecipes] = useState(false);


  useEffect(() => {
    if (pantry.length > 0) {
      void handleFindRecipes(pantry);
    }
  }, [pantry]);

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
        return prev;
      }
      return [...prev, ingredient];
    });
  }

  function handleRemoveIngredient(ingredientId) {
    const updated = pantry.filter((item) => item.id !== ingredientId);
    setPantry(updated);

    if (updated.length === 0) {
      setRecipes([]);
      setHasSearchedRecipes(false);
      setRecipesError(null);
    }
  }

  function handleClearPantry() {
    setPantry([]);
    setRecipes([]);
    setHasSearchedRecipes(false);
    setRecipesError(null);
  }

  async function handleFindRecipes(ingredient = pantry) {
    if (pantry.length === 0) return;

    try {
      setRecipesLoading(true);
      setRecipesError(null);
      setHasSearchedRecipes(true);

      const response = await fetch(`${API_URL}/api/recipes/suggest`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          ingredientIds: pantry.map((item) => item.id),
        }),
      });

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const data = await response.json();
      setRecipes(data);
    } catch {
      setRecipesError("Could not load recipe suggestions. Please try again.");
      setRecipes([]);
    } finally {
      setRecipesLoading(false);
    }
  }

  return (
    <main className="app-container">
      <header className="app-header">
        <h1>
          <Link to="/" className="brand-link">
            Dikotla
          </Link>
        </h1>
        <p>Find recipes from what you already have in your kitchen.</p>
        
      </header>
      
      <Routes>
        <Route
          path="/"
          element={
            <>
              <StatusBanner />
              <div className={`workspace-grid${pantry.length === 0 ? " workspace-grid--empty" : ""}`}>
                <IngredientSearch onSelectIngredient={handleAddIngredient} />
                <PantryBasket
                  items={pantry}
                  onRemove={handleRemoveIngredient}
                  onClear={handleClearPantry}
                  isSearching={recipesLoading}
                />
              </div>

              <RecipeGrid
                recipes={recipes}
                loading={recipesLoading}
                error={recipesError}
                hasSearched={hasSearchedRecipes}
                pantryCount={pantry.length}
              />
            </>
          }
        />

        <Route 
          path="/recipes/:id" 
          element={<RecipeDetail pantry={pantry} />} />

        <Route
          path="*"
          element={
            <section className="not-found-box">
              <h2>Page not found</h2>
              <Link to="/" className="back-btn">
                ← Back to Dikotla
              </Link>
            </section>
          }
        />
      </Routes>
    </main>
  );
}

export default App;