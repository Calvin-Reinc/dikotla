package org.dikotla.backend.recipe.dto;

import java.util.List;

public record RecipeSuggestRequest(List<Long> ingredientIds) {
}