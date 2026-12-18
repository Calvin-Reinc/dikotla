package org.dikotla.backend.user.repository;

import org.dikotla.backend.user.model.SavedRecipe;
import org.dikotla.backend.user.model.SavedRecipeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SavedRecipeRepository extends JpaRepository<SavedRecipe, SavedRecipeId> {

    @Query("""
            SELECT sr
            FROM SavedRecipe sr
            JOIN FETCH sr.recipe
            WHERE sr.id.userId = :userId
            ORDER BY sr.savedAt DESC
            """)
    List<SavedRecipe> findAllByUserIdWithRecipe(@Param("userId") Long userId);
}
