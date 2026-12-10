package org.dikotla.backend.recipe.service;

import org.dikotla.backend.exception.ResourceNotFoundException;
import org.dikotla.backend.recipe.dto.RecipeDetailResponse;
import org.dikotla.backend.recipe.model.Recipe;
import org.dikotla.backend.recipe.repository.RecipeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public RecipeDetailResponse getRecipeById(Long id) {
        Recipe recipe = recipeRepository.findByIdWithIngredients(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found with id: " + id));

        return RecipeDetailResponse.from(recipe);
    }
}