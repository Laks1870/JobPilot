package com.example.jobpilot.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {
  @ExceptionHandler({JobNotFoundException.class, CandidateNotFoundException.class,
          ResumeNotFoundException.class})
  public ResponseEntity<ErrorResponse> notFound(RuntimeException e) {
    return build(HttpStatus.NOT_FOUND,e.getMessage());
  }
  @ExceptionHandler({DuplicateEmailException.class, DuplicateSavedJobException.class})
  public ResponseEntity<ErrorResponse> conflict(RuntimeException e) {
    return build(HttpStatus.CONFLICT,e.getMessage());
  }
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> badRequest(IllegalArgumentException e) {
    return build(HttpStatus.BAD_REQUEST,getMessage());
  }
  @ExceptionHandler(ResumeParseException.class)
  public ResponseEntity<ErrorResponse> unprocessable(ResumeParseException e) {
    return build(HttpStatus.UNPROCESSABLE_ENTITY,e.getMessage());
  }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getField() + ": " + f.getDefaultMessage())
            .collect(Collectors.joining("; "));
    return build(HttpStatus.BAD_REQUEST, message);
  }
  private static ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
    return ResponseEntity.status(status)
            .body(new ErrorResponse(status.value(), status.getReasonPhrase(), message, Instant.now()));
  }
}
