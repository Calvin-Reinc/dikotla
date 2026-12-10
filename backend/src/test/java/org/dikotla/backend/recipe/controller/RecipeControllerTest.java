package org.dikotla.backend.recipe.controller;

import org.dikotla.backend.exception.GlobalExceptionHandler;
import org.dikotla.backend.exception.ResourceNotFoundException;
import org.dikotla.backend.recipe.dto.RecipeDetailResponse;
import org.dikotla.backend.recipe.dto.RecipeIngredientResponse;
import org.dikotla.backend.recipe.service.RecipeMatchService;
import org.dikotla.backend.recipe.service.RecipeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
@Import(GlobalExceptionHandler.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @MockitoBean
    private RecipeMatchService recipeMatchService;

    @Test
    void getRecipeByIdReturnsRecipeDetails() throws Exception {
        RecipeDetailResponse response = new RecipeDetailResponse(
                1L,
                "Tomato Soup",
                "A simple soup",
                25,
                4,
                "Simmer the tomatoes.",
                List.of(new RecipeIngredientResponse(12L, "Tomato", 2.5, "cups"))
        );
        when(recipeService.getRecipeById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/recipes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Tomato Soup"))
                .andExpect(jsonPath("$.prepTime").value(25))
                .andExpect(jsonPath("$.instructions").value("Simmer the tomatoes."))
                .andExpect(jsonPath("$.ingredients[0].ingredientId").value(12))
                .andExpect(jsonPath("$.ingredients[0].name").value("Tomato"))
                .andExpect(jsonPath("$.ingredients[0].quantity").value(2.5))
                .andExpect(jsonPath("$.ingredients[0].unit").value("cups"));
    }

    @Test
    void getMissingRecipeReturnsStandardNotFoundResponse() throws Exception {
        when(recipeService.getRecipeById(9999L))
                .thenThrow(new ResourceNotFoundException("Recipe not found with id: 9999"));

        mockMvc.perform(get("/api/recipes/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Recipe not found with id: 9999"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getRecipeWithNonNumericIdReturnsStandardBadRequestResponse() throws Exception {
        mockMvc.perform(get("/api/recipes/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid request"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
