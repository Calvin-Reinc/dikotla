package org.dikotla.backend.ingredient.service;

import org.dikotla.backend.ingredient.dto.IngredientResponse;
import org.dikotla.backend.ingredient.model.Ingredient;
import org.dikotla.backend.ingredient.repository.IngredientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredientServiceTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private IngredientService ingredientService;

    @Test
    void searchReturnsEmptyListWithoutRepositoryCallForBlankQueries() {
        assertEquals(List.of(), ingredientService.search(null));
        assertEquals(List.of(), ingredientService.search(""));
        assertEquals(List.of(), ingredientService.search(" \t\n "));

        verify(ingredientRepository, never())
                .findTop15ByNameContainingIgnoreCaseOrderByNameAsc(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void searchTrimsQueryAndMapsMatchingIngredients() {
        Ingredient tomato = new Ingredient("Tomato", "Vegetable");
        ReflectionTestUtils.setField(tomato, "id", 12L);
        when(ingredientRepository.findTop15ByNameContainingIgnoreCaseOrderByNameAsc("tom"))
                .thenReturn(List.of(tomato));

        List<IngredientResponse> responses = ingredientService.search("  tom  ");

        assertEquals(1, responses.size());
        assertEquals(new IngredientResponse(12L, "Tomato", "Vegetable"), responses.get(0));
        verify(ingredientRepository)
                .findTop15ByNameContainingIgnoreCaseOrderByNameAsc("tom");
    }
}
