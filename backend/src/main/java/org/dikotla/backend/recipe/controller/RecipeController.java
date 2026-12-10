package org.dikotla.backend.recipe.controller;

import org.dikotla.backend.recipe.dto.RecipeDetailResponse;
import org.dikotla.backend.recipe.service.RecipeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/{id}")
    public RecipeDetailResponse getRecipeById(@PathVariable Long id) {
        return recipeService.getRecipeById(id);
    }
}