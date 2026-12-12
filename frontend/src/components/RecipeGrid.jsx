import RecipeCard from "./RecipeCard";

function RecipeGrid({ recipes, loading, error, hasSearched, pantryCount }) {
  function renderContent() {
    if (pantryCount === 0) {
      return (
        <p className="recipes-message">
          Add ingredients to your pantry first to get recipe suggestions.
        </p>
      );
    }

    if (loading) {
      return <p className="recipes-message">Finding matching recipes...</p>;
    }

    if (error) {
      return <p className="recipes-error">{error}</p>;
    }

    if (!hasSearched) {
      return (
        <p className="recipes-message">
          Click <strong>Find Recipes</strong> to see what you can cook right now.
        </p>
      );
    }

    if (recipes.length === 0) {
      return (
        <p className="recipes-message">
          No matching recipes found for your current pantry. Try adding a few staples like onion, garlic, or egg.
        </p>
      );
    }

    return (
      <div className="recipe-grid">
        {recipes.map((recipe) => (
          <RecipeCard key={recipe.id} recipe={recipe} />
        ))}
      </div>
    );
  }

  return (
    <section className="suggestions-section">
      <h2>
        Recipe Suggestions
        {hasSearched && !loading && !error && pantryCount > 0
          ? ` (${recipes.length})`
          : ""}
      </h2>
      {renderContent()}
    </section>
  );
}

export default RecipeGrid;