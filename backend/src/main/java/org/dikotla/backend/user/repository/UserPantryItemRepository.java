package org.dikotla.backend.user.repository;

import org.dikotla.backend.user.model.UserPantryItem;
import org.dikotla.backend.user.model.UserPantryItemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserPantryItemRepository extends JpaRepository<UserPantryItem, UserPantryItemId> {

    @Query("""
            SELECT upi
            FROM UserPantryItem upi
            JOIN FETCH upi.ingredient
            WHERE upi.id.userId = :userId
            ORDER BY upi.ingredient.name ASC
            """)
    List<UserPantryItem> findAllByUserIdWithIngredient(@Param("userId") Long userId);

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM UserPantryItem upi WHERE upi.id.userId = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}