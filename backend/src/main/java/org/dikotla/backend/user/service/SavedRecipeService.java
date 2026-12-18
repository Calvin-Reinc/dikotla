package org.dikotla.backend.user.service;


import org.dikotla.backend.exception.ResourceNotFoundException;
import org.dikotla.backend.recipe.model.Recipe;
import org.dikotla.backend.recipe.repository.RecipeRepository;
import org.dikotla.backend.user.dto.SavedRecipeDto;
import org.dikotla.backend.user.model.SavedRecipe;
import org.dikotla.backend.user.model.SavedRecipeId;
import org.dikotla.backend.user.model.User;
import org.dikotla.backend.user.repository.SavedRecipeRepository;
import org.dikotla.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SavedRecipeService {

    private final SavedRecipeRepository savedRecipeRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;

    public SavedRecipeService(
            SavedRecipeRepository savedRecipeRepository,
            UserRepository userRepository,
            RecipeRepository recipeRepository) {
        this.savedRecipeRepository = savedRecipeRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public List<SavedRecipeDto> getSavedRecipes(String email) {
        User user = findUserByEmail(email);

        return savedRecipeRepository.findAllByUserIdWithRecipe(user.getId())
                .stream()
                .map(SavedRecipeDto::from)
                .toList();
    }

    @Transactional
    public void saveRecipe(String email, Long recipeId) {
        User user = findUserByEmail(email);
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found with id: " + recipeId));

        SavedRecipeId id = new SavedRecipeId(user.getId(), recipe.getId());

        // Idempotent: if already saved, do nothing instead of failing on duplicate PK
        if (!savedRecipeRepository.existsById(id)) {
            savedRecipeRepository.save(new SavedRecipe(user, recipe));
        }
    }

    @Transactional
    public void removeSavedRecipe(String email, Long recipeId) {
        User user = findUserByEmail(email);
        SavedRecipeId id = new SavedRecipeId(user.getId(), recipeId);

        // Idempotent: removes the bookmark if present, or safely does nothing if already absent
        savedRecipeRepository.deleteById(id);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
