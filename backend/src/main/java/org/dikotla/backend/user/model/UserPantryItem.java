package org.dikotla.backend.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.dikotla.backend.ingredient.model.Ingredient;

import java.time.Instant;

@Entity
@Table(name = "user_pantry_items")
public class UserPantryItem {

    @EmbeddedId
    private UserPantryItemId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("ingredientId")
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt = Instant.now();

    protected UserPantryItem() {
        // Required by JPA
    }

    public UserPantryItem(User user, Ingredient ingredient) {
        this.id = new UserPantryItemId(user.getId(), ingredient.getId());
        this.user = user;
        this.ingredient = ingredient;
    }

    public UserPantryItemId getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public Instant getAddedAt() {
        return addedAt;
    }
}