package org.dikotla.backend.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.dikotla.backend.recipe.model.Recipe;

import java.time.Instant;

@Entity
@Table(name = "saved_recipes")
public class SavedRecipe {

    @EmbeddedId
    private SavedRecipeId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("recipeId")
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Column(name = "saved_at", nullable = false, updatable = false)
    private Instant savedAt = Instant.now();

    protected SavedRecipe() {
        // Required by JPA
    }

    public SavedRecipe(User user, Recipe recipe) {
        this.id = new SavedRecipeId(user.getId(), recipe.getId());
        this.user = user;
        this.recipe = recipe;
    }

    public SavedRecipeId getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public Instant getSavedAt() {
        return savedAt;
    }
}
