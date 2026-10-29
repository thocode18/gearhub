package dev.gearhub.common;

import java.util.Map;
import java.util.UUID;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class Errors {
  @ExceptionHandler(
      org.springframework.web.context.request.async.AsyncRequestNotUsableException.class)
  void disconnected(
      org.springframework.web.context.request.async.AsyncRequestNotUsableException e) {
    // A closed SSE socket cannot receive the normal JSON error envelope.
    LoggerFactory.getLogger(Errors.class).debug("Async client disconnected: {}", e.getMessage());
  }

  @ExceptionHandler(Problem.class)
  ResponseEntity<?> business(Problem e) {
    return ResponseEntity.status(e.status).body(Map.of("code", e.code, "message", e.getMessage()));
  }

  @ExceptionHandler({
    MethodArgumentNotValidException.class,
    IllegalArgumentException.class,
    org.springframework.http.converter.HttpMessageNotReadableException.class
  })
  ResponseEntity<?> invalid(Exception e) {
    return ResponseEntity.badRequest()
        .body(Map.of("code", "VALIDATION", "message", "Vui lòng kiểm tra dữ liệu nhập."));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<?> conflict(Exception e) {
    return ResponseEntity.status(409)
        .body(Map.of("code", "CONFLICT", "message", "Dữ liệu bị trùng hoặc không còn hợp lệ."));
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<?> unexpected(Exception e) {
    String trace = UUID.randomUUID().toString();
    LoggerFactory.getLogger(Errors.class).error("Error {}", trace, e);
    return ResponseEntity.internalServerError()
        .body(
            Map.of(
                "code", "SERVER_ERROR", "message", "Không thể xử lý yêu cầu.", "traceId", trace));
  }
}
