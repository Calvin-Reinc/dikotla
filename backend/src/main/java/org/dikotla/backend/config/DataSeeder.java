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
        if (ingredientRepository.count() > 0) {
            log.info("Ingredients already seeded, skipping.");
            return;
        }

        try (InputStream is = new ClassPathResource("data/ingredients.json").getInputStream()) {
            List<IngredientSeed> seeds = jsonMapper.readValue(is, new TypeReference<>() {});
            List<Ingredient> entities = seeds.stream()
                    .map(s -> new Ingredient(s.name().trim().toLowerCase(), s.category().trim().toLowerCase()))
                    .toList();
            ingredientRepository.saveAll(entities);
            log.info("Seeded {} ingredients.", entities.size());
        }
    }

    private void seedRecipes() throws Exception {
        if (recipeRepository.count() > 0) {
            log.info("Recipes already seeded, skipping.");
            return;
        }

        Map<String, Ingredient> ingredientByName = ingredientRepository.findAll().stream()
                .collect(Collectors.toMap(
                        i -> i.getName().toLowerCase(),
                        i -> i
                ));

        try (InputStream is = new ClassPathResource("data/recipes.json").getInputStream()) {
            List<RecipeSeed> seeds = jsonMapper.readValue(is, new TypeReference<>() {});
            List<Recipe> recipes = seeds.stream()
                    .map(seed -> toRecipeEntity(seed, ingredientByName))
                    .toList();
            recipeRepository.saveAll(recipes);
            log.info("Seeded {} recipes.", recipes.size());
        }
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