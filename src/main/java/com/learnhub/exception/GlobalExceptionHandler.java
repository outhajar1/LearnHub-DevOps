package com.learnhub.exception;

import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  ResponseEntity<?> notFound(RuntimeException e) {
    return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
  }

  @ExceptionHandler({
    ConflictException.class,
    org.springframework.dao.DataIntegrityViolationException.class,
  })
  ResponseEntity<?> conflict(Exception e) {
    return ResponseEntity.status(409).body(
      Map.of(
        "error",
        e instanceof ConflictException
          ? e.getMessage()
          : "Duplicate value or record still in use"
      )
    );
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> validation(MethodArgumentNotValidException e) {
    Map<String, String> errors = new LinkedHashMap<>();
    e.getBindingResult()
      .getFieldErrors()
      .forEach(x -> errors.put(x.getField(), x.getDefaultMessage()));
    return ResponseEntity.badRequest().body(errors);
  }

  @ExceptionHandler({
    IllegalArgumentException.class,
    jakarta.validation.ConstraintViolationException.class,
  })
  ResponseEntity<?> badRequest(Exception e) {
    return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
  }
}
