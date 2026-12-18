package org.dikotla.backend.user.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdatePantryRequest(
        @NotNull(message = "ingredientIds is required")
        List<@NotNull(message = "ingredientId cannot be null") Long> ingredientIds
) {}