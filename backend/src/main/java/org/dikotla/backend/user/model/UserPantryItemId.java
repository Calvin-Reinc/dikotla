package org.dikotla.backend.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UserPantryItemId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "ingredient_id")
    private Long ingredientId;

    protected UserPantryItemId() {
        // Required by JPA
    }

    public UserPantryItemId(Long userId, Long ingredientId) {
        this.userId = userId;
        this.ingredientId = ingredientId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserPantryItemId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(ingredientId, that.ingredientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, ingredientId);
    }
}
