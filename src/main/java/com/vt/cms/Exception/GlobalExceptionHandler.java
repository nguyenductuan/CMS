package com.vt.cms.Exception;

import com.vt.cms.base.response.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  /** Xử lý handle validation. Tham số và kết quả tuân theo chữ ký phương thức. */
  public ResponseEntity<ApiResponse> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
    return ResponseEntity.badRequest().body(new ApiResponse(400, "Dữ liệu không hợp lệ", errors));
  }

  @ExceptionHandler(ConstraintViolationException.class)
  /** Xử lý handle constraint violation. Tham số và kết quả tuân theo chữ ký phương thức. */
  public ResponseEntity<ApiResponse> handleConstraintViolation(ConstraintViolationException ex) {
    log.info("Constraint validation failed: {}", ex.getMessage());
    return ResponseEntity.badRequest()
        .body(new ApiResponse(400, "Tham số yêu cầu không hợp lệ", null));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  /** Xử lý handle not readable. Tham số và kết quả tuân theo chữ ký phương thức. */
  public ResponseEntity<ApiResponse> handleNotReadable(HttpMessageNotReadableException ex) {
    log.debug("Malformed request body", ex);
    return ResponseEntity.badRequest().body(new ApiResponse(400, "Dữ liệu không hợp lệ", null));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  /** Xử lý handle illegal argument. Tham số và kết quả tuân theo chữ ký phương thức. */
  public ResponseEntity<ApiResponse> handleIllegalArgument(IllegalArgumentException ex) {
    log.info("Request rejected: {}", ex.getMessage());
    return ResponseEntity.badRequest().body(new ApiResponse(400, ex.getMessage(), null));
  }

  @ExceptionHandler(BusinessException.class)
  /** Xử lý handle business exception. Tham số và kết quả tuân theo chữ ký phương thức. */
  public ResponseEntity<ApiResponse> handleBusinessException(BusinessException ex) {
    log.info("Business rule rejected: code={}, message={}", ex.getCode(), ex.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(new ApiResponse(409, ex.getMessage(), Map.of("code", ex.getCode())));
  }

  @ExceptionHandler(IllegalStateException.class)
  /** Xử lý handle illegal state. Tham số và kết quả tuân theo chữ ký phương thức. */
  public ResponseEntity<ApiResponse> handleIllegalState(IllegalStateException ex) {
    log.info("Business state conflict: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(new ApiResponse(409, ex.getMessage(), null));
  }

  @ExceptionHandler(Exception.class)
  /** Xử lý handle exception. Tham số và kết quả tuân theo chữ ký phương thức. */
  public ResponseEntity<ApiResponse> handleException(Exception ex) {
    log.error("Unhandled application exception", ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new ApiResponse(500, "Hệ thống đang bận"));
  }
}
