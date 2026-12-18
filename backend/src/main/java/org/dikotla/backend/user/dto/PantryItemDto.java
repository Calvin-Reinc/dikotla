package org.dikotla.backend.user.dto;

import org.dikotla.backend.ingredient.model.Ingredient;
import org.dikotla.backend.user.model.UserPantryItem;

import java.time.Instant;

public record PantryItemDto(
        Long id,
        String name,
        String category,
        Instant addedAt
) {
    public static PantryItemDto from(UserPantryItem item) {
        Ingredient ingredient = item.getIngredient();
        return new PantryItemDto(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getCategory(),
                item.getAddedAt()
        );
    }
}