package org.dikotla.backend.ingredient.controller;

import org.dikotla.backend.ingredient.dto.IngredientResponse;
import org.dikotla.backend.ingredient.service.IngredientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @GetMapping
    public List<IngredientResponse> searchIngredients(
            @RequestParam(name = "q", required = false) String query) {
        return ingredientService.search(query);
    }
}