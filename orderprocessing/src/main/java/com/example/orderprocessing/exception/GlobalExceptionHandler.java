package com.example.orderprocessing.exception;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req, null);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<ApiError.FieldErrorItem> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> ApiError.FieldErrorItem.builder()
                        .field(fe.getField())
                        .message(resolveFieldErrorMessage(fe))
                        .rejectedValue(fe.getRejectedValue())
                        .build())
                .collect(Collectors.toList());

        String summary = "Validation failed for request body.";
        return build(HttpStatus.BAD_REQUEST, summary, req, fieldErrors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
        List<ApiError.FieldErrorItem> items = ex.getConstraintViolations().stream()
                .map(this::toFieldErrorItem)
                .collect(Collectors.toList());
        return build(HttpStatus.BAD_REQUEST, "Constraint violation.", req, items);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest req) {
        ApiError.FieldErrorItem item = ApiError.FieldErrorItem.builder()
                .field(ex.getParameterName())
                .message("Required request parameter is missing")
                .rejectedValue(null)
                .build();
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req, List.of(item));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        String msg = "Malformed JSON request or invalid value: " + rootMessage(ex);
        return build(HttpStatus.BAD_REQUEST, msg, req, null);
    }

    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ApiError> handleErrorResponseException(ErrorResponseException ex, HttpServletRequest req) {
        var code = ex.getStatusCode();
        return build(HttpStatus.valueOf(code.value()), rootMessage(ex), req, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAny(Exception ex, HttpServletRequest req) {
        log.error("Unhandled exception at {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error occurred.", req, null);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, HttpServletRequest req,
                                           List<ApiError.FieldErrorItem> fieldErrors) {
        ApiError body = ApiError.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(req.getRequestURI())
                .errors(fieldErrors == null || fieldErrors.isEmpty() ? null : fieldErrors)
                .build();
        return new ResponseEntity<>(body, new HttpHeaders(), status);
    }

    private ApiError.FieldErrorItem toFieldErrorItem(ConstraintViolation<?> cv) {
        String field = cv.getPropertyPath() == null ? null : cv.getPropertyPath().toString();
        return ApiError.FieldErrorItem.builder()
                .field(field)
                .message(cv.getMessage())
                .rejectedValue(cv.getInvalidValue())
                .build();
    }

    private String resolveFieldErrorMessage(FieldError fe) {
        String msg = fe.getDefaultMessage();
        if (msg != null && !msg.isBlank()) return msg;
        return "Invalid value";
    }

    private String rootMessage(Throwable ex) {
        Throwable t = ex;
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() == null ? ex.getMessage() : t.getMessage();
    }

}
