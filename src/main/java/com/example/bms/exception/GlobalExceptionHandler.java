package com.example.bms.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(NotFoundAppException.class)
  public ResponseEntity<ApiError> handleNotFound(NotFoundAppException ex, HttpServletRequest req) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), req.getRequestURI(), null);
  }

  @ExceptionHandler(BadRequestAppException.class)
  public ResponseEntity<ApiError> handleBadRequest(BadRequestAppException ex, HttpServletRequest req) {
    return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req.getRequestURI(), null);
  }

  @ExceptionHandler({AccessDeniedAppException.class, AccessDeniedException.class})
  public ResponseEntity<ApiError> handleAccessDenied(Exception ex, HttpServletRequest req) {
    return build(HttpStatus.FORBIDDEN, ex.getMessage(), req.getRequestURI(), null);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
    List<ApiError.FieldViolation> violations = ex.getBindingResult()
        .getAllErrors()
        .stream()
        .map(err -> {
          String field = err instanceof FieldError fe ? fe.getField() : err.getObjectName();
          return new ApiError.FieldViolation(field, err.getDefaultMessage());
        })
        .toList();

    return build(HttpStatus.BAD_REQUEST, "Validation failed", req.getRequestURI(), violations);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
    List<ApiError.FieldViolation> violations = ex.getConstraintViolations().stream()
        .map(v -> new ApiError.FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
        .toList();
    return build(HttpStatus.BAD_REQUEST, "Validation failed", req.getRequestURI(), violations);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", req.getRequestURI(), null);
  }

  private ResponseEntity<ApiError> build(HttpStatus status, String message, String path, List<ApiError.FieldViolation> violations) {
    ApiError err = new ApiError(
        Instant.now(),
        status.value(),
        status.getReasonPhrase(),
        message,
        path,
        violations
    );
    return ResponseEntity.status(status).body(err);
  }
}
