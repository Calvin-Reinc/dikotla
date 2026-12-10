package org.dikotla.backend.recipe.service;

import org.dikotla.backend.exception.ResourceNotFoundException;
import org.dikotla.backend.ingredient.model.Ingredient;
import org.dikotla.backend.recipe.dto.RecipeDetailResponse;
import org.dikotla.backend.recipe.model.Recipe;
import org.dikotla.backend.recipe.repository.RecipeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeService recipeService;

    @Test
    void getRecipeByIdReturnsMappedRecipeDetailsWhenRecipeExists() {
        Recipe recipe = new Recipe(
                "Tomato Soup",
                "A simple soup",
                25,
                4,
                "Simmer the tomatoes."
        );
        ReflectionTestUtils.setField(recipe, "id", 1L);
        Ingredient ingredient = new Ingredient("Tomato", "Vegetable");
        ReflectionTestUtils.setField(ingredient, "id", 12L);
        recipe.addIngredient(ingredient, 2.5, "cups");
        when(recipeRepository.findByIdWithIngredients(1L)).thenReturn(Optional.of(recipe));

        RecipeDetailResponse response = recipeService.getRecipeById(1L);

        assertEquals(1L, response.id());
        assertEquals("Tomato Soup", response.title());
        assertEquals(25, response.prepTime());
        assertEquals("Simmer the tomatoes.", response.instructions());
        assertEquals(1, response.ingredients().size());
        assertEquals(12L, response.ingredients().get(0).ingredientId());
        assertEquals("Tomato", response.ingredients().get(0).name());
        assertEquals(2.5, response.ingredients().get(0).quantity());
        assertEquals("cups", response.ingredients().get(0).unit());
        verify(recipeRepository).findByIdWithIngredients(1L);
    }

    @Test
    void getRecipeByIdThrowsWhenRecipeDoesNotExist() {
        when(recipeRepository.findByIdWithIngredients(9999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> recipeService.getRecipeById(9999L)
        );

        assertEquals("Recipe not found with id: 9999", exception.getMessage());
        verify(recipeRepository).findByIdWithIngredients(9999L);
    }
}
