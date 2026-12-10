package org.dikotla.backend.recipe.dto;

import org.dikotla.backend.recipe.model.RecipeIngredient;

public record RecipeIngredientResponse(
        Long ingredientId,
        String name,
        double quantity,
        String unit
) {
    public static RecipeIngredientResponse from(RecipeIngredient ri) {
        return new RecipeIngredientResponse(
                ri.getIngredient().getId(),
                ri.getIngredient().getName(),
                ri.getQuantity(),
                ri.getUnit()
        );
    }
}