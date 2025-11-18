package com.hackerrank.sample.presentation.common.handler;

import com.hackerrank.sample.application.exception.BadResourceRequestException;
import com.hackerrank.sample.application.exception.NoSuchResourceFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBadRequest_shouldReturn400WithMessage() {
        // given
        BadResourceRequestException ex = new BadResourceRequestException("Bad request");

        // when
        ResponseEntity<String> response = handler.handleBadRequest(ex);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Bad request");
    }

    @Test
    void handleNotFound_shouldReturn404WithMessage() {
        // given
        NoSuchResourceFoundException ex = new NoSuchResourceFoundException("Not found");

        // when
        ResponseEntity<String> response = handler.handleNotFound(ex);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Not found");
    }

    @Test
    void handleGeneric_shouldReturn500WithMessage() {
        // given
        Exception ex = new Exception("Internal error");

        // when
        ResponseEntity<String> response = handler.handleGeneric(ex);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("Internal error");
    }

    @Test
    void handleConstraint_shouldReturn400WithFieldMessage() {
        // given
        MethodArgumentNotValidException ex = Mockito.mock(MethodArgumentNotValidException.class);
        FieldError fieldError = new FieldError("productRequestDTO",
                "name",
                "Product name is mandatory");
        when(ex.getFieldError()).thenReturn(fieldError);

        // when
        ResponseEntity<String> response = handler.handleConstraint(ex);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Product name is mandatory");
    }

    @Test
    void handleMethodValidationException_shouldReturn400WithDetailArgument() {
        // given
        HandlerMethodValidationException ex =
                Mockito.mock(HandlerMethodValidationException.class);
        when(ex.getDetailMessageArguments()).thenReturn(new Object[]{"Invalid UUID format"});

        // when
        ResponseEntity<String> response = handler.handleMethodValidationException(ex);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Invalid UUID format");
    }
}