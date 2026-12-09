package com.epam.workload.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import jakarta.validation.ConstraintViolationException;
import java.util.Map;

@RestControllerAdvice
public class WorkloadExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(WorkloadExceptionHandler.class);

    @ExceptionHandler(TrainerWorkloadNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(TrainerWorkloadNotFoundException exception) {
        LOG.error("Trainer workload not found", exception);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Trainer workload not found"));
    }

    @ExceptionHandler(InvalidWorkloadChangeException.class)
    public ResponseEntity<Map<String, String>> handleInvalidChange(InvalidWorkloadChangeException exception) {
        LOG.error("Invalid workload change", exception);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Invalid workload change"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException exception) {
        LOG.error("Invalid workload request", exception);
        return ResponseEntity.badRequest().body(Map.of("message", "Invalid workload request"));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraintViolation(ConstraintViolationException exception) {
        LOG.error("Invalid request parameters", exception);
        return ResponseEntity.badRequest().body(Map.of("message", "Invalid request parameters"));
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            WorkloadUsernameMismatchException.class
    })
    public ResponseEntity<Map<String, String>> handleMalformedRequest(Exception exception) {
        LOG.error("Invalid request", exception);
        return ResponseEntity.badRequest().body(Map.of("message", "Invalid request"));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDatabaseFailure(DataAccessException exception) {
        LOG.error("Trainer workload storage is unavailable", exception);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", "Trainer workload storage is unavailable"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception exception) {
        LOG.error("Unexpected error while processing trainer workload", exception);
        return ResponseEntity.internalServerError()
                .body(Map.of("message", "Internal server error"));
    }
}
