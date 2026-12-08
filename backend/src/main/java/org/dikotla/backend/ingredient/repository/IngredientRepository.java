package org.dikotla.backend.ingredient.repository;

import org.dikotla.backend.ingredient.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    List<Ingredient> findTop15ByNameContainingIgnoreCaseOrderByNameAsc(String name);
}