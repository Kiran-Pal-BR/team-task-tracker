package com.example.tasktracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void resourceNotFoundProducesNotFoundResponse() {
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleResourceNotFound(
                new ResourceNotFoundException("Project was not found"));

        assertErrorResponse(response, HttpStatus.NOT_FOUND, "Project was not found");
    }

    @Test
    void badRequestProducesClientErrorResponse() {
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleBadRequest(
                new BadRequestException("Invalid project name"));

        assertErrorResponse(response, HttpStatus.BAD_REQUEST, "Invalid project name");
    }

    @Test
    void integrityViolationProducesConflictResponse() {
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("duplicate key"));

        assertErrorResponse(response, HttpStatus.CONFLICT, "Database constraint violation or duplicate entry");
    }

    @Test
    void unexpectedExceptionReturnsGenericInternalErrorMessage() {
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleGlobalException(
                new IllegalStateException("sensitive internal details"));

        assertErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.");
        assertThat(response.getBody()).doesNotContainValue("sensitive internal details");
    }

    private void assertErrorResponse(ResponseEntity<Map<String, Object>> response,
                                     HttpStatus expectedStatus,
                                     String expectedMessage) {
        assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
        assertThat(response.getBody())
                .containsEntry("status", expectedStatus.value())
                .containsEntry("error", expectedStatus.getReasonPhrase())
                .containsEntry("message", expectedMessage);
        assertThat(response.getBody().get("timestamp")).isInstanceOf(LocalDateTime.class);
    }
}