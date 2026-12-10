package org.dikotla.backend.recipe.controller;

import org.dikotla.backend.recipe.dto.RecipeDetailResponse;
import org.dikotla.backend.recipe.dto.RecipeSuggestRequest;
import org.dikotla.backend.recipe.dto.RecipeSuggestionResponse;
import org.dikotla.backend.recipe.service.RecipeMatchService;
import org.dikotla.backend.recipe.service.RecipeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;
    private final RecipeMatchService recipeMatchService;

    public RecipeController(RecipeService recipeService, RecipeMatchService recipeMatchService) {
        this.recipeService = recipeService;
        this.recipeMatchService = recipeMatchService;
    }

    @GetMapping("/{id}")
    public RecipeDetailResponse getRecipeById(@PathVariable Long id) {
        return recipeService.getRecipeById(id);
    }

    @PostMapping("/suggest")
    public List<RecipeSuggestionResponse> suggestRecipes(
            @RequestBody(required = false) RecipeSuggestRequest request) {
        List<Long> ingredientIds = (request == null) ? List.of() : request.ingredientIds();
        return recipeMatchService.suggestRecipes(ingredientIds);
    }
}