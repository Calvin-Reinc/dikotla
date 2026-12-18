package org.dikotla.backend.user.controller;

import org.dikotla.backend.config.SecurityConfig;
import org.dikotla.backend.exception.GlobalExceptionHandler;
import org.dikotla.backend.exception.ResourceNotFoundException;
import org.dikotla.backend.security.JwtAuthFilter;
import org.dikotla.backend.security.JwtService;
import org.dikotla.backend.user.dto.PantryItemDto;
import org.dikotla.backend.user.dto.SavedRecipeDto;
import org.dikotla.backend.user.dto.UpdatePantryRequest;
import org.dikotla.backend.user.service.PantrySyncService;
import org.dikotla.backend.user.service.SavedRecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, JwtService.class, GlobalExceptionHandler.class})
class UserControllerTest {

    private static final String EMAIL = "user@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SavedRecipeService savedRecipeService;

    @MockitoBean
    private PantrySyncService pantrySyncService;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private String token;

    @BeforeEach
    void setUpValidToken() {
        UserDetails user = User.withUsername(EMAIL)
                .password("unused")
                .roles("USER")
                .build();
        token = jwtService.generateToken(new org.dikotla.backend.user.model.User(EMAIL, "unused"));
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(user);
    }

    @Test
    void allUserEndpointsRejectRequestsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/users/me/saved-recipes"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/users/me/saved-recipes/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/users/me/saved-recipes/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/users/me/pantry"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/users/me/pantry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ingredientIds\":[]}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenAllowsAccessToAllUserEndpoints() throws Exception {
        when(savedRecipeService.getSavedRecipes(EMAIL)).thenReturn(List.of(
                new SavedRecipeDto(7L, "Tomato Soup", "A simple soup", 25, 4,
                        Instant.parse("2026-01-01T00:00:00Z"))));
        when(pantrySyncService.getPantry(EMAIL)).thenReturn(List.of(
                new PantryItemDto(12L, "Tomato", "Produce", Instant.parse("2026-01-01T00:00:00Z"))));
        when(pantrySyncService.replacePantry(EMAIL, new UpdatePantryRequest(List.of(12L))))
                .thenReturn(List.of(
                new PantryItemDto(12L, "Tomato", "Produce", Instant.parse("2026-01-01T00:00:00Z"))));

        mockMvc.perform(get("/api/users/me/saved-recipes").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].title").value("Tomato Soup"));
        mockMvc.perform(post("/api/users/me/saved-recipes/7").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/users/me/saved-recipes/7").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/users/me/pantry").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(12))
                .andExpect(jsonPath("$[0].name").value("Tomato"));
        mockMvc.perform(put("/api/users/me/pantry")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ingredientIds\":[12]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(12));

        verify(savedRecipeService).saveRecipe(EMAIL, 7L);
        verify(savedRecipeService).removeSavedRecipe(EMAIL, 7L);
        verify(pantrySyncService).replacePantry(EMAIL, new UpdatePantryRequest(List.of(12L)));
    }

    @Test
    void invalidTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/users/me/pantry")
                        .header("Authorization", String.join(" ", "Bearer", "invalid-token")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void pantryRejectsMissingIngredientIds() throws Exception {
        mockMvc.perform(put("/api/users/me/pantry")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void pantryRejectsNullIngredientId() throws Exception {
        mockMvc.perform(put("/api/users/me/pantry")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ingredientIds\":[null]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void nonNumericRecipeIdReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/users/me/saved-recipes/not-a-number")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void missingRecipeReturnsNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Recipe not found with id: 999"))
                .when(savedRecipeService).saveRecipe(EMAIL, 999L);

        mockMvc.perform(post("/api/users/me/saved-recipes/999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Recipe not found with id: 999"));
    }
}
