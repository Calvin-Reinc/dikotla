import { useEffect, useState } from "react";
import { Link, Route, Routes} from "react-router-dom";
import { API_URL } from "./config";
import { useAuth } from "./context/useAuth";
import IngredientSearch from "./components/IngredientSearch";
import PantryBasket from "./components/PantryBasket";
import ProtectedRoute from "./components/ProtectedRoute";
import RecipeGrid from "./components/RecipeGrid";
import RecipeDetail from "./components/RecipeDetail";
import StatusBanner from "./components/StatusBanner";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";

import "./App.css";

const PANTRY_STORAGE_KEY = "dikotla_pantry";

function App() {
  const { user, isAuthenticated, logout } = useAuth();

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
  const [recipesError, setRecipesError] = useState(null);
  const [settledKey, setSettledKey] = useState("");

  const pantryKey = pantry.map((item) => item.id).join(",");
  const hasSearchedRecipes = pantry.length > 0;
  const recipesLoading = pantry.length > 0 && pantryKey !== settledKey;

  useEffect(() => {
    if (!pantryKey) return;

    let cancelled = false;
    const ingredientIds = pantryKey.split(",").map(Number);

    fetch(`${API_URL}/api/recipes/suggest`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ ingredientIds }),
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`);
        }
        return response.json();
      })
      .then((data) => {
        if (!cancelled) {
          setRecipes(data);
          setRecipesError(null);
          setSettledKey(pantryKey);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setRecipes([]);
          setRecipesError("Could not load recipe suggestions. Please try again.");
          setSettledKey(pantryKey);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [pantryKey]);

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
      setRecipesError(null);
      setSettledKey("");
    }
  }

  function handleClearPantry() {
    setPantry([]);
    setRecipes([]);
    setRecipesError(null);
    setSettledKey("");
  }

  return (
    <main className="app-container">
      <header className="app-header">
        <div className="header-top">
          <div>
            <h1>
              <Link to="/" className="brand-link">
                Dikotla
              </Link>
            </h1>
            <p>Find recipes from what you already have in your kitchen.</p>
          </div>

          <nav className="app-nav" aria-label="Account navigation">
            {isAuthenticated ? (
              <>
                <Link to="/saved" className="nav-link">
                  Saved Recipes
                </Link>
                <span className="nav-user">{user.email}</span>
                <button
                  type="button"
                  className="nav-btn nav-btn--secondary"
                  onClick={logout}
                >
                  Logout
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="nav-link">
                  Login
                </Link>
                <Link to="/register" className="nav-btn">
                  Register
                </Link>
              </>
            )}
          </nav>
        </div>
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
          element={<RecipeDetail pantry={pantry} />}
        />

        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        <Route
          path="/saved"
          element={
            <ProtectedRoute>
              <section className="auth-card">
                <h2>Saved Recipes</h2>
                <p className="auth-subtitle">
                  You are signed in as {user?.email}. Bookmarked recipes UI is coming in the next story!
                </p>
                <Link to="/" className="back-btn">
                  Back to Pantry
                </Link>
              </section>
            </ProtectedRoute>
          }
        />

        <Route
          path="*"
          element={
            <section className="not-found-box">
              <h2>Page not found</h2>
              <p className="not-found-message">
                The page you are looking for does not exist.
              </p>
              <Link className="back-btn" to="/">
                Back to suggestions
              </Link>
            </section>
          }
        />
      </Routes>
    </main>
  );
}

export default App;