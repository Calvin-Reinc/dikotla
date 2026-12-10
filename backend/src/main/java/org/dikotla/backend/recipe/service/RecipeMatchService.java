package org.dikotla.backend.recipe.service;

import org.dikotla.backend.recipe.dto.RecipeSuggestionResponse;
import org.dikotla.backend.recipe.model.Recipe;
import org.dikotla.backend.recipe.model.RecipeIngredient;
import org.dikotla.backend.recipe.repository.RecipeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class RecipeMatchService {

    private final RecipeRepository recipeRepository;

    public RecipeMatchService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public List<RecipeSuggestionResponse> suggestRecipes(List<Long> ingredientIds) {
        if (ingredientIds == null || ingredientIds.isEmpty()) {
            return List.of();
        }

        Set<Long> pantryIds = ingredientIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (pantryIds.isEmpty()) {
            return List.of();
        }

        return recipeRepository.findAllWithIngredients().stream()
                .map(recipe -> scoreRecipe(recipe, pantryIds))
                .flatMap(Optional::stream)
                .sorted(Comparator
                        .comparingInt(RecipeSuggestionResponse::matchPercent).reversed()
                        .thenComparing(Comparator.comparingInt(RecipeSuggestionResponse::matchedCount).reversed())
                        .thenComparingInt(RecipeSuggestionResponse::prepTime)
                        .thenComparing(RecipeSuggestionResponse::title))
                .toList();
    }

    private Optional<RecipeSuggestionResponse> scoreRecipe(Recipe recipe, Set<Long> pantryIds) {
        List<RecipeIngredient> recipeIngredients = recipe.getIngredients();
        int totalCount = recipeIngredients.size();
        if (totalCount == 0) {
            return Optional.empty();
        }

        int matchedCount = (int) recipeIngredients.stream()
                .filter(ri -> pantryIds.contains(ri.getIngredient().getId()))
                .count();

        if (matchedCount == 0) {
            return Optional.empty();
        }

        int missingCount = totalCount - matchedCount;
        int matchPercent = (int) Math.round((matchedCount * 100.0) / totalCount);

        return Optional.of(new RecipeSuggestionResponse(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getPrepTimeMinutes(),
                matchedCount,
                totalCount,
                missingCount,
                matchPercent
        ));
    }
}