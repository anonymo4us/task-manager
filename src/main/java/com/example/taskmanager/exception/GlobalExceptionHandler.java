package com.example.taskmanager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;


@RestControllerAdvice
public class GlobalExceptionHandler {

  public record ApiError(String error, String message) {}

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException exception) {
    ApiError body = new ApiError("Not Found",
            exception.getMessage());

    return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(body);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
    String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining("; "));
    ApiError body = new ApiError("Validation Failed", message);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException exception) {
    ApiError body = new ApiError("Bad Request", "Request body is missing or malformed");
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler(ResourceConflictException.class)
  public ResponseEntity<ApiError> handleConflict(ResourceConflictException exception) {
    ApiError body = new ApiError("Conflict",
            exception.getMessage());

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(body);
  }

  @ExceptionHandler(InvalidTaskStatusTransitionException.class)
  public ResponseEntity<ApiError> handleInvalidStatusTransition(
          InvalidTaskStatusTransitionException exception) {
    ApiError body = new ApiError("Conflict", exception.getMessage());
    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(body);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ApiError> handleTypeMismatch(
          MethodArgumentTypeMismatchException exception) {

    ApiError body = new ApiError(
            "Bad Request",
            "Invalid parameter: " + exception.getName()
    );

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(body);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException exception) {
    ApiError body = new ApiError("Bad Request", exception.getMessage());

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(body);
  }
}
