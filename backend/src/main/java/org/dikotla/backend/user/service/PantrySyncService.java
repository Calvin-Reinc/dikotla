package org.dikotla.backend.user.service;

import org.dikotla.backend.exception.ResourceNotFoundException;
import org.dikotla.backend.ingredient.model.Ingredient;
import org.dikotla.backend.ingredient.repository.IngredientRepository;
import org.dikotla.backend.user.dto.PantryItemDto;
import org.dikotla.backend.user.dto.UpdatePantryRequest;
import org.dikotla.backend.user.model.User;
import org.dikotla.backend.user.model.UserPantryItem;
import org.dikotla.backend.user.repository.UserPantryItemRepository;
import org.dikotla.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PantrySyncService {

    private final UserPantryItemRepository userPantryItemRepository;
    private final UserRepository userRepository;
    private final IngredientRepository ingredientRepository;

    public PantrySyncService(
            UserPantryItemRepository userPantryItemRepository,
            UserRepository userRepository,
            IngredientRepository ingredientRepository) {
        this.userPantryItemRepository = userPantryItemRepository;
        this.userRepository = userRepository;
        this.ingredientRepository = ingredientRepository;
    }

    @Transactional(readOnly = true)
    public List<PantryItemDto> getPantry(String email) {
        User user = findUserByEmail(email);

        return userPantryItemRepository.findAllByUserIdWithIngredient(user.getId())
                .stream()
                .map(PantryItemDto::from)
                .toList();
    }

    @Transactional
    public List<PantryItemDto> replacePantry(String email, UpdatePantryRequest request) {
        User user = findUserByEmail(email);
        List<Long> uniqueIds = request.ingredientIds().stream()
                .distinct()
                .toList();

        // 1. Validate submitted ingredient IDs exist before modifying anything
        List<Ingredient> ingredients = uniqueIds.isEmpty()
                ? List.of()
                : ingredientRepository.findAllById(uniqueIds);

        if (ingredients.size() != uniqueIds.size()) {
            Set<Long> foundIds = ingredients.stream()
                    .map(Ingredient::getId)
                    .collect(Collectors.toSet());
            List<Long> missingIds = uniqueIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new ResourceNotFoundException("Ingredients not found with ids: " + missingIds);
        }

        // 2. Immediately delete the old pantry rows in Postgres
        userPantryItemRepository.deleteAllByUserId(user.getId());

        if (ingredients.isEmpty()) {
            return List.of();
        }

        // 3. Insert the new pantry rows and return them sorted A-Z
        List<UserPantryItem> newItems = ingredients.stream()
                .map(ingredient -> new UserPantryItem(user, ingredient))
                .toList();

        return userPantryItemRepository.saveAll(newItems).stream()
                .sorted(Comparator.comparing(item -> item.getIngredient().getName()))
                .map(PantryItemDto::from)
                .toList();
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}