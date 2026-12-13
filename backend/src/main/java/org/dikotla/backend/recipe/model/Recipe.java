package org.dikotla.backend.recipe.model;

import org.dikotla.backend.ingredient.model.Ingredient;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "prep_time_minutes", nullable = false)
    private int prepTimeMinutes;

    @Column(nullable = false)
    private int servings;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String instructions;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    protected Recipe() {} // Required by JPA

    public Recipe(String title, String description, int prepTimeMinutes, int servings, String instructions) {
        this.title = title;
        this.description = description;
        this.prepTimeMinutes = prepTimeMinutes;
        this.servings = servings;
        this.instructions = instructions;
    }

    public void addIngredient(Ingredient ingredient, double quantity, String unit) {
        this.ingredients.add(new RecipeIngredient(this, ingredient, quantity, unit));
    }
    public void updateDetails(String description, int prepTimeMinutes, int servings, String instructions) {
        this.description = description;
        this.prepTimeMinutes = prepTimeMinutes;
        this.servings = servings;
        this.instructions = instructions;
    }


    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getPrepTimeMinutes() { return prepTimeMinutes; }
    public int getServings() { return servings; }
    public String getInstructions() { return instructions; }
    public List<RecipeIngredient> getIngredients() { return ingredients; }
}