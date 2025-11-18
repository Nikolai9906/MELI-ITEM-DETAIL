package com.hackerrank.sample.presentation.common.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

/**
 * DTO used for incoming requests when creating/updating a model.
 */
@Builder
public record ProductRequestDTO(
        @NotBlank(message = "Product name is mandatory")
        String name,
        @NotBlank(message = "Product category is mandatory")
        String category,
        @NotNull(message = "Product price is mandatory")
        @DecimalMin(value = "0.00", inclusive = false, message = "Price must be greater than zero")
        @Digits(integer = 15, fraction = 2, message = "Price must have up to 15 digits and 2 decimal places")
        BigDecimal price
) {}
