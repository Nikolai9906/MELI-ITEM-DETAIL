package com.hackerrank.sample.presentation.common.dto;

import lombok.Builder;

import java.math.BigDecimal;

/**
 * DTO used for outbound responses.
 */
@Builder
public record ProductResponseDTO(
        String id,
        String name,
        String category,
        BigDecimal price
) {}
