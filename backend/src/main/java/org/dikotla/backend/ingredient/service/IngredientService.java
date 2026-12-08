package org.dikotla.backend.ingredient.service;

import org.dikotla.backend.ingredient.dto.IngredientResponse;
import org.dikotla.backend.ingredient.repository.IngredientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Transactional(readOnly = true)
    public List<IngredientResponse> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }

        return ingredientRepository
                .findTop15ByNameContainingIgnoreCaseOrderByNameAsc(query.trim())
                .stream()
                .map(IngredientResponse::from)
                .toList();
    }
}