package org.dikotla.backend.config;

import org.dikotla.backend.ingredient.model.Ingredient;
import org.dikotla.backend.ingredient.repository.IngredientRepository;
import org.dikotla.backend.recipe.model.Recipe;
import org.dikotla.backend.recipe.repository.RecipeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;
    private final JsonMapper jsonMapper;

    public DataSeeder(
            IngredientRepository ingredientRepository,
            RecipeRepository recipeRepository,
            JsonMapper jsonMapper) {
        this.ingredientRepository = ingredientRepository;
        this.recipeRepository = recipeRepository;
        this.jsonMapper = jsonMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        seedIngredients();
        seedRecipes();
    }

    private void seedIngredients() throws Exception {
        Map<String, Ingredient> existingByName = ingredientRepository.findAll().stream()
                .collect(Collectors.toMap(i -> i.getName().toLowerCase(), i -> i));

        try (InputStream is = new ClassPathResource("data/ingredients.json").getInputStream()) {
            List<IngredientSeed> seeds = jsonMapper.readValue(is, new TypeReference<>() {});
            int added = 0;
            int updated = 0;

            for (IngredientSeed s : seeds) {
                String name = s.name().trim().toLowerCase();
                String category = s.category().trim().toLowerCase();

                Ingredient existing = existingByName.get(name);
                if (existing == null) {
                    ingredientRepository.save(new Ingredient(name, category));
                    added++;
                } else if (!existing.getCategory().equals(category)) {
                    existing.setCategory(category);
                    ingredientRepository.save(existing);
                    updated++;
                }
            }
            log.info("Ingredients sync complete: {} added, {} updated.", added, updated);
        }
    }

    private void seedRecipes() throws Exception {
        Map<String, Ingredient> ingredientByName = ingredientRepository.findAll().stream()
                .collect(Collectors.toMap(i -> i.getName().toLowerCase(), i -> i));

        Map<String, Recipe> existingByTitle = recipeRepository.findAllWithIngredients().stream()
                .collect(Collectors.toMap(r -> r.getTitle().toLowerCase(), r -> r));

        try (InputStream is = new ClassPathResource("data/recipes.json").getInputStream()) {
            List<RecipeSeed> seeds = jsonMapper.readValue(is, new TypeReference<>() {});
            int added = 0;
            int updated = 0;

            for (RecipeSeed seed : seeds) {
                String title = seed.title().trim();
                String description = seed.description().trim();
                String instructions = String.join("\n", seed.steps());

                Recipe existing = existingByTitle.get(title.toLowerCase());
                if (existing == null) {
                    recipeRepository.save(toRecipeEntity(seed, ingredientByName));
                    added++;
                } else if (hasRecipeChanged(existing, seed, description, instructions)) {
                    existing.updateDetails(description, seed.prepTimeMinutes(), seed.servings(), instructions);
                    existing.getIngredients().clear();
                    recipeRepository.saveAndFlush(existing); // flush DELETEs before re-inserting

                    for (RecipeIngredientSeed item : seed.ingredients()) {
                        Ingredient ingredient = resolveIngredient(item.name(), title, ingredientByName);
                        existing.addIngredient(ingredient, item.quantity(), item.unit());
                    }
                    recipeRepository.save(existing);
                    updated++;
                }
            }
            log.info("Recipes sync complete: {} added, {} updated.", added, updated);
        }
    }

    private boolean hasRecipeChanged(
            Recipe existing,
            RecipeSeed seed,
            String description,
            String instructions) {
        if (!existing.getDescription().equals(description)
                || existing.getPrepTimeMinutes() != seed.prepTimeMinutes()
                || existing.getServings() != seed.servings()
                || !existing.getInstructions().equals(instructions)) {
            return true;
        }

        Set<String> currentIngredients = existing.getIngredients().stream()
                .map(ri -> ri.getIngredient().getName().toLowerCase() + "|" + ri.getQuantity() + "|" + ri.getUnit())
                .collect(Collectors.toSet());

        Set<String> seedIngredients = seed.ingredients().stream()
                .map(i -> i.name().trim().toLowerCase() + "|" + i.quantity() + "|" + i.unit())
                .collect(Collectors.toSet());

        return !currentIngredients.equals(seedIngredients);
    }

    private Ingredient resolveIngredient(
            String name,
            String recipeTitle,
            Map<String, Ingredient> ingredientByName) {
        Ingredient ingredient = ingredientByName.get(name.trim().toLowerCase());
        if (ingredient == null) {
            throw new IllegalStateException(
                    "Recipe '" + recipeTitle + "' references unknown ingredient: '" + name + "'");
        }
        return ingredient;
    }

    private Recipe toRecipeEntity(RecipeSeed seed, Map<String, Ingredient> ingredientByName) {
        String instructions = String.join("\n", seed.steps());
        Recipe recipe = new Recipe(
                seed.title().trim(),
                seed.description().trim(),
                seed.prepTimeMinutes(),
                seed.servings(),
                instructions
        );
        // check if the recipeIngredient its in ingredients
        for (RecipeIngredientSeed item : seed.ingredients()) {
            String key = item.name().trim().toLowerCase();
            Ingredient ingredient = ingredientByName.get(key);
            if (ingredient == null) {
                throw new IllegalStateException(
                        "Recipe '" + seed.title() + "' references unknown ingredient: '" + item.name() + "'");
            }
            recipe.addIngredient(ingredient, item.quantity(), item.unit());
        }
        return recipe;
    }

    private record IngredientSeed(String name, String category) {}

    private record RecipeSeed(
            String title,
            String description,
            int prepTimeMinutes,
            int servings,
            List<RecipeIngredientSeed> ingredients,
            List<String> steps) {}

    private record RecipeIngredientSeed(String name, double quantity, String unit) {}
}