function RecipeCard({ recipe }) {
  const { title, prepTime, matchedCount, totalCount, missingCount, matchPercent } = recipe;

  let badgeClass = "match-badge match-badge--low";
  if (matchPercent === 100) {
    badgeClass = "match-badge match-badge--full";
  } else if (matchPercent >= 50) {
    badgeClass = "match-badge match-badge--good";
  }

  let missingText = `Missing ${missingCount} ingredients`;
  if (missingCount === 0) {
    missingText = "You have all ingredients!";
  } else if (missingCount === 1) {
    missingText = "Missing 1 ingredient";
  }

  return (
    <article className="recipe-card">
      <div className="recipe-card-top">
        <h3 className="recipe-card-title">{title}</h3>
        <span className={badgeClass}>
          {matchedCount}/{totalCount} matched · {matchPercent}%
        </span>
      </div>

      <div className="recipe-card-meta">
        <span>Prep time: {prepTime} mins</span>
        <span className={missingCount === 0 ? "recipe-ready" : "recipe-missing"}>
          {missingText}
        </span>
      </div>
    </article>
  );
}

export default RecipeCard;