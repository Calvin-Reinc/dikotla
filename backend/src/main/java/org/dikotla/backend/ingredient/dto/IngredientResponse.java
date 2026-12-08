package org.dikotla.backend.ingredient.dto;

import org.dikotla.backend.ingredient.model.Ingredient;

public record IngredientResponse(
        Long id,
        String name,
        String category
) {
    public static IngredientResponse from(Ingredient ingredient) {
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getCategory()
        );
    }
}