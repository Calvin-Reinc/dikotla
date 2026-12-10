package org.dikotla.backend.recipe.repository;

import org.dikotla.backend.recipe.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    @Query("""
            SELECT DISTINCT r
            FROM Recipe r
            LEFT JOIN FETCH r.ingredients ri
            LEFT JOIN FETCH ri.ingredient
            WHERE r.id = :id
            """)
    Optional<Recipe> findByIdWithIngredients(@Param("id") Long id);

    @Query("""
            SELECT DISTINCT r
            FROM Recipe r
            LEFT JOIN FETCH r.ingredients ri
            LEFT JOIN FETCH ri.ingredient
            """)
    List<Recipe> findAllWithIngredients();
}