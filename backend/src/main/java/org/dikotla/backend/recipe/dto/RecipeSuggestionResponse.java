package org.dikotla.backend.recipe.dto;

public record RecipeSuggestionResponse(
        Long id,
        String title,
        int prepTime,
        int matchedCount,
        int totalCount,
        int missingCount,
        int matchPercent
) {
}