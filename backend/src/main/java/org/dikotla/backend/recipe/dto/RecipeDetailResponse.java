package org.dikotla.backend.recipe.dto;

import org.dikotla.backend.recipe.model.Recipe;

import java.util.List;

public record RecipeDetailResponse(
        Long id,
        String title,
        String description,
        int prepTime,
        int servings,
        String instructions,
        List<RecipeIngredientResponse> ingredients
) {
    public static RecipeDetailResponse from(Recipe recipe) {
        List<RecipeIngredientResponse> ingredientDtos = recipe.getIngredients().stream()
                .map(RecipeIngredientResponse::from)
                .toList();

        return new RecipeDetailResponse(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getPrepTimeMinutes(),
                recipe.getServings(),
                recipe.getInstructions(),
                ingredientDtos
        );
    }
}