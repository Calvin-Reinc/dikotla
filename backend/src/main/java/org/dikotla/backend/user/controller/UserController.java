package org.dikotla.backend.user.controller;

import jakarta.validation.Valid;
import org.dikotla.backend.user.dto.PantryItemDto;
import org.dikotla.backend.user.dto.SavedRecipeDto;
import org.dikotla.backend.user.dto.UpdatePantryRequest;
import org.dikotla.backend.user.service.PantrySyncService;
import org.dikotla.backend.user.service.SavedRecipeService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final SavedRecipeService savedRecipeService;
    private final PantrySyncService pantrySyncService;

    public UserController(
            SavedRecipeService savedRecipeService,
            PantrySyncService pantrySyncService) {
        this.savedRecipeService = savedRecipeService;
        this.pantrySyncService = pantrySyncService;
    }

    @GetMapping("/saved-recipes")
    public List<SavedRecipeDto> getSavedRecipes(
            @AuthenticationPrincipal UserDetails currentUser) {
        return savedRecipeService.getSavedRecipes(currentUser.getUsername());
    }

    @PostMapping("/saved-recipes/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveRecipe(
            @AuthenticationPrincipal UserDetails currentUser,
            @PathVariable Long recipeId) {
        savedRecipeService.saveRecipe(currentUser.getUsername(), recipeId);
    }

    @DeleteMapping("/saved-recipes/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSavedRecipe(
            @AuthenticationPrincipal UserDetails currentUser,
            @PathVariable Long recipeId) {
        savedRecipeService.removeSavedRecipe(currentUser.getUsername(), recipeId);
    }

    @GetMapping("/pantry")
    public List<PantryItemDto> getPantry(
            @AuthenticationPrincipal UserDetails currentUser) {
        return pantrySyncService.getPantry(currentUser.getUsername());
    }

    @PutMapping("/pantry")
    public List<PantryItemDto> replacePantry(
            @AuthenticationPrincipal UserDetails currentUser,
            @Valid @RequestBody UpdatePantryRequest request) {
        return pantrySyncService.replacePantry(currentUser.getUsername(), request);
    }
}