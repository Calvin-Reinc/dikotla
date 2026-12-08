package org.dikotla.backend.recipe.repository;

import org.dikotla.backend.recipe.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
}