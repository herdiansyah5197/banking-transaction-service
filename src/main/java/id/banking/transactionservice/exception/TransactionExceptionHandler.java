package id.banking.transactionservice.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.util.Set;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class TransactionExceptionHandler extends ResponseEntityExceptionHandler {
    private final ObjectMapper objectMapper;

    public record ApiError(String errorCode, String sourceSystem, String message) {}

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Object> coreError(FeignException e) {
        if (Set.of(400, 404, 409, 422).contains(e.status())) {
            try {
                JsonNode body = objectMapper.readTree(e.contentUTF8());
                if (body != null && body.path("errorCode").isTextual() && body.path("message").isTextual()) {
                    return ResponseEntity.status(e.status()).body(new ApiError(
                            body.get("errorCode").asText(), "core-simulation", body.get("message").asText()));
                }
            } catch (java.io.IOException ignored) {
                // An upstream HTML/plain-text error must not become an invalid API response.
            }
        }
        HttpStatus status = e.status() < 0 || e.status() == 503 || e.status() == 504
                ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY;
        log.warn("Core call failed with status {}", e.status());
        return error(status, "transaction-002", "Core service unavailable; retry transfers with the same idempotency key");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getField() + ": " + field.getDefaultMessage())
                .sorted().distinct().collect(java.util.stream.Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, "transaction-001", message);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return error(HttpStatus.BAD_REQUEST, "transaction-001", "Malformed JSON request");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception e) {
        log.error("Unexpected transaction service error", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "transaction-003", "Internal server error");
    }

    private ResponseEntity<Object> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, "transaction-service", message));
    }
}
