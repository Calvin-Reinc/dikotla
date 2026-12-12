import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { API_URL } from "../config";

function RecipeDetail({ pantry }) {
  const { id } = useParams();
  const navigate = useNavigate();

  const [recipe, setRecipe] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const controller = new AbortController();

    async function fetchRecipe() {
      try {
        setLoading(true);
        setError(null);

        const response = await fetch(`${API_URL}/api/recipes/${id}`, {
          signal: controller.signal,
        });

        if (response.status === 404) {
          throw new Error("Recipe not found.");
        }
        if (!response.ok) {
          throw new Error("Could not load recipe details.");
        }

        const data = await response.json();
        setRecipe(data);
      } catch (err) {
        if (err.name === "AbortError") return;
        setError(err.message || "Could not load recipe details.");
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    fetchRecipe();

    return () => controller.abort();
  }, [id]);

  if (loading) {
    return (
      <section className="recipe-detail">
        <button type="button" className="back-btn" onClick={() => navigate("/")}>
          ← Back to suggestions
        </button>
        <p className="recipes-message">Loading recipe details...</p>
      </section>
    );
  }

  if (error || !recipe) {
    return (
      <section className="recipe-detail">
        <button type="button" className="back-btn" onClick={() => navigate("/")}>
          ← Back to suggestions
        </button>
        <p className="recipes-error">{error || "Recipe not found."}</p>
      </section>
    );
  }

  const pantryIds = new Set(pantry.map((item) => item.id));
  const haveCount = recipe.ingredients.filter((item) =>
    pantryIds.has(item.ingredientId)
  ).length;
  const steps = recipe.instructions
    .split("\n")
    .filter((step) => step.trim().length > 0);

  return (
    <article className="recipe-detail">
      <button type="button" className="back-btn" onClick={() => navigate("/")}>
        ← Back to suggestions
      </button>

      <header className="detail-header">
        <h2>{recipe.title}</h2>
        <p className="detail-description">{recipe.description}</p>

        <div className="detail-meta">
          <span>Prep time: {recipe.prepTime} mins</span>
          <span>Servings: {recipe.servings}</span>
          <span>
            Pantry check: {haveCount}/{recipe.ingredients.length} ingredients
          </span>
        </div>
      </header>

      <section className="detail-section">
        <h3>Ingredients</h3>
        <ul className="detail-ingredients-list">
          {recipe.ingredients.map((item) => {
            const haveIt = pantryIds.has(item.ingredientId);
            //prints unit if it exists, otherwise just prints quantity
            const amount = item.unit
              ? `${item.quantity} ${item.unit}`
              : `${item.quantity}`;

            return (
              <li
                key={item.ingredientId}
                className={`detail-ingredient-row ${
                  haveIt ? "ingredient-row--have" : "ingredient-row--missing"
                }`}
              >
                <span className="detail-ingredient-text">
                  <strong>{amount}</strong>{" "}
                  <span className="ingredient-name">{item.name}</span>
                </span>

                <span
                  className={`ingredient-badge ${
                    haveIt ? "ingredient-badge--have" : "ingredient-badge--missing"
                  }`}
                >
                  {haveIt ? "✓ Have" : "Missing"}
                </span>
              </li>
            );
          })}
        </ul>
      </section>

      <section className="detail-section">
        <h3>Instructions</h3>
        <ol className="recipe-steps">
          {steps.map((step, index) => (
            <li key={index}>{step}</li>
          ))}
        </ol>
      </section>
    </article>
  );
}

export default RecipeDetail;