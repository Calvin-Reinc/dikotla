package org.dikotla.backend.user.dto;

import org.dikotla.backend.recipe.model.Recipe;
import org.dikotla.backend.user.model.SavedRecipe;

import java.time.Instant;

public record SavedRecipeDto(
        Long id,
        String title,
        String description,
        int prepTimeMinutes,
        int servings,
        Instant savedAt
) {
    public static SavedRecipeDto from(SavedRecipe savedRecipe) {
        Recipe recipe = savedRecipe.getRecipe();
        return new SavedRecipeDto(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getPrepTimeMinutes(),
                recipe.getServings(),
                savedRecipe.getSavedAt()
        );
    }
}
