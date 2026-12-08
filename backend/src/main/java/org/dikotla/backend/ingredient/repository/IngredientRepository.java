package org.dikotla.backend.ingredient.repository;

import org.dikotla.backend.ingredient.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
}