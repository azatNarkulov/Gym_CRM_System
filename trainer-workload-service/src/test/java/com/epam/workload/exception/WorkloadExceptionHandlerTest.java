package com.epam.workload.exception;

import com.epam.workload.controller.TrainerWorkloadController;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class WorkloadExceptionHandlerTest {

    private final WorkloadExceptionHandler handler = new WorkloadExceptionHandler();

    @Test
    void mapsMissingWorkloadToNotFound() {
        assertResponse(HttpStatus.NOT_FOUND, "Trainer workload not found",
                handler.handleNotFound(new TrainerWorkloadNotFoundException("trainer.username")));
    }

    @Test
    void mapsInvalidChangeToConflict() {
        assertResponse(HttpStatus.CONFLICT, "Invalid workload change",
                handler.handleInvalidChange(new InvalidWorkloadChangeException()));
    }

    @Test
    void mapsInvalidBodyToBadRequest() throws Exception {
        MethodParameter parameter = new MethodParameter(TrainerWorkloadController.class
                .getMethod("getMonthlyWorkload", String.class, int.class, int.class), 0);
        var exception = new MethodArgumentNotValidException(parameter, new BeanPropertyBindingResult("target", "name"));

        assertResponse(HttpStatus.BAD_REQUEST, "Invalid workload request", handler.handleValidation(exception));
    }

    @Test
    void mapsInvalidParametersToBadRequest() {
        assertResponse(HttpStatus.BAD_REQUEST, "Invalid request parameters",
                handler.handleConstraintViolation(new ConstraintViolationException(Set.of())));
    }

    @Test
    void mapsMalformedRequestsToBadRequest() {
        assertResponse(HttpStatus.BAD_REQUEST, "Invalid request",
                handler.handleMalformedRequest(new HttpMessageNotReadableException("bad", mock(HttpInputMessage.class))));
        assertResponse(HttpStatus.BAD_REQUEST, "Invalid request",
                handler.handleMalformedRequest(new WorkloadUsernameMismatchException()));
    }

    @Test
    void mapsDatabaseFailureToServiceUnavailable() {
        assertResponse(HttpStatus.SERVICE_UNAVAILABLE, "Trainer workload storage is unavailable",
                handler.handleDatabaseFailure(new DataAccessResourceFailureException("mongo is down")));
    }

    @Test
    void mapsUnexpectedFailureToInternalServerError() {
        assertResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                handler.handleUnexpected(new IllegalStateException("boom")));
    }

    private void assertResponse(HttpStatus status, String message, ResponseEntity<Map<String, String>> response) {
        assertEquals(status, response.getStatusCode());
        assertEquals(Map.of("message", message), response.getBody());
    }
}
