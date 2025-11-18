package com.hackerrank.sample.application.config.validators;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UUIDValidatorTest {

    private final UUIDValidator validator = new UUIDValidator();

    @Test
    void isValid_shouldReturnFalseWhenNull() {
        assertThat(validator.isValid(null, null)).isFalse();
    }

    @Test
    void isValid_shouldReturnTrueForValidUUID() {
        String valid = "123e4567-e89b-12d3-a456-426614174000";
        assertThat(validator.isValid(valid, null)).isTrue();
    }

    @Test
    void isValid_shouldReturnFalseForInvalidUUID() {
        String invalid = "not-a-uuid";
        assertThat(validator.isValid(invalid, null)).isFalse();
    }
}