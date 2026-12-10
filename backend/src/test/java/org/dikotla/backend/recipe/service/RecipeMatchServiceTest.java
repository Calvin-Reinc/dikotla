package org.dikotla.backend.recipe.service;

import org.dikotla.backend.ingredient.model.Ingredient;
import org.dikotla.backend.recipe.dto.RecipeSuggestionResponse;
import org.dikotla.backend.recipe.model.Recipe;
import org.dikotla.backend.recipe.repository.RecipeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipeMatchServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeMatchService recipeMatchService;

    @Test
    void suggest_whenAllIngredientsMatch_returns100Percent() {
        Recipe recipe = recipeWith(1L, "Tomato Soup", 20, 10L, 20L);
        when(recipeRepository.findAllWithIngredients()).thenReturn(List.of(recipe));

        List<RecipeSuggestionResponse> suggestions =
                recipeMatchService.suggestRecipes(List.of(10L, 20L));

        assertEquals(1, suggestions.size());
        assertEquals(new RecipeSuggestionResponse(1L, "Tomato Soup", 20, 2, 2, 0, 100),
                suggestions.get(0));
        verify(recipeRepository).findAllWithIngredients();
    }

    @Test
    void suggest_whenSomeIngredientsMatch_returnsExactPartialCounts() {
        Recipe recipe = recipeWith(2L, "Bean Stew", 35, 10L, 20L, 30L);
        when(recipeRepository.findAllWithIngredients()).thenReturn(List.of(recipe));

        List<RecipeSuggestionResponse> suggestions = recipeMatchService.suggestRecipes(List.of(10L, 30L));

        assertEquals(new RecipeSuggestionResponse(2L, "Bean Stew", 35, 2, 3, 1, 67),
                suggestions.get(0));
    }

    @Test
    void suggest_whenNoIngredientsMatch_excludesRecipe() {
        when(recipeRepository.findAllWithIngredients())
                .thenReturn(List.of(recipeWith(3L, "Pasta", 15, 10L, 20L)));

        List<RecipeSuggestionResponse> suggestions = recipeMatchService.suggestRecipes(List.of(99L));

        assertEquals(List.of(), suggestions);
    }

    @Test
    void suggest_whenPantryIsEmpty_returnsEmptyWithoutRepositoryCall() {
        assertEquals(List.of(), recipeMatchService.suggestRecipes(List.of()));
        assertEquals(List.of(), recipeMatchService.suggestRecipes(null));

        verifyNoInteractions(recipeRepository);
    }

    @Test
    void suggest_whenRecipesHaveDifferentMatchPercentages_sortsHighestFirst() {
        Recipe partial = recipeWith(4L, "Partial", 20, 10L, 20L, 30L);
        Recipe low = recipeWith(5L, "Low", 10, 10L, 30L, 40L);
        Recipe full = recipeWith(6L, "Full", 40, 10L, 20L);
        when(recipeRepository.findAllWithIngredients()).thenReturn(List.of(partial, low, full));

        List<RecipeSuggestionResponse> suggestions =
                recipeMatchService.suggestRecipes(List.of(10L, 20L));

        assertEquals(List.of(100, 67, 33),
                suggestions.stream().map(RecipeSuggestionResponse::matchPercent).toList());
        assertEquals(List.of(6L, 4L, 5L),
                suggestions.stream().map(RecipeSuggestionResponse::id).toList());
    }

    @Test
    void suggest_whenRecipeHasNoIngredients_excludesItWithoutDivisionByZero() {
        Recipe emptyRecipe = recipeWith(7L, "Empty Recipe", 5);
        Recipe matchingRecipe = recipeWith(8L, "Toast", 5, 10L);
        when(recipeRepository.findAllWithIngredients()).thenReturn(List.of(emptyRecipe, matchingRecipe));

        List<RecipeSuggestionResponse> suggestions = recipeMatchService.suggestRecipes(List.of(10L));

        assertEquals(1, suggestions.size());
        assertEquals(8L, suggestions.get(0).id());
        assertEquals(100, suggestions.get(0).matchPercent());
    }

    @Test
    void suggest_whenPantryHasExtraAndDuplicateIds_countsRecipeMatchesOncePerRecipeIngredient() {
        Recipe recipe = recipeWith(9L, "Omelette", 10, 10L, 20L, 30L);
        when(recipeRepository.findAllWithIngredients()).thenReturn(List.of(recipe));

        List<RecipeSuggestionResponse> suggestions =
                recipeMatchService.suggestRecipes(List.of(10L, 10L, 20L, 999L));

        assertEquals(new RecipeSuggestionResponse(9L, "Omelette", 10, 2, 3, 1, 67),
                suggestions.get(0));
        verify(recipeRepository).findAllWithIngredients();
    }

    @Test
    void suggest_whenPercentagesTie_sortsByMatchedCountThenPrepTimeThenTitle() {
        Recipe titleTieBreak = recipeWith(10L, "Zulu", 25, 10L, 30L);
        Recipe fasterTieBreak = recipeWith(11L, "Faster", 15, 10L, 30L);
        Recipe alphabeticTieBreak = recipeWith(13L, "Alpha", 25, 10L, 30L);
        Recipe matchedCountTieBreak = recipeWith(12L, "Matched More", 30, 10L, 20L, 30L, 40L);
        when(recipeRepository.findAllWithIngredients())
                .thenReturn(List.of(titleTieBreak, fasterTieBreak, matchedCountTieBreak, alphabeticTieBreak));

        List<RecipeSuggestionResponse> suggestions =
                recipeMatchService.suggestRecipes(List.of(10L, 20L));

        assertEquals(List.of(12L, 11L, 13L, 10L),
                suggestions.stream().map(RecipeSuggestionResponse::id).toList());
    }

    private static Recipe recipeWith(Long id, String title, int prepTime, Long... ingredientIds) {
        Recipe recipe = new Recipe(title, "", prepTime, 1, "");
        ReflectionTestUtils.setField(recipe, "id", id);
        for (Long ingredientId : ingredientIds) {
            Ingredient ingredient = new Ingredient("Ingredient " + ingredientId, "Test");
            ReflectionTestUtils.setField(ingredient, "id", ingredientId);
            recipe.addIngredient(ingredient, 1, "unit");
        }
        return recipe;
    }
}
