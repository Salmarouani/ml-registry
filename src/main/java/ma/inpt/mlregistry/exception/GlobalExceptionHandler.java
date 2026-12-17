package ma.inpt.mlregistry.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> notFound(ResourceNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler(ParamsNotValidException.class)
    public ResponseEntity<?> invalidParams(ParamsNotValidException e) {
        return error(HttpStatus.BAD_REQUEST, "PARAMS_NOT_VALID", e.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<?> badParameter(Exception e) {
        return error(HttpStatus.BAD_REQUEST, "PARAMS_NOT_VALID", "Invalid URL parameter");
    }

    @ExceptionHandler(BodyNotValidException.class)
    public ResponseEntity<?> invalidBody(BodyNotValidException e) {
        return error(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validation(MethodArgumentNotValidException e) {
        Map<String, String> details = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f ->
                details.put(f.getField(), String.valueOf(f.getDefaultMessage())));
        return ResponseEntity.badRequest().body(Map.of("error", "BODY_NOT_VALID",
                "message", "Request validation failed", "details", details));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> malformed(HttpMessageNotReadableException e) {
        return error(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID", "Invalid JSON, field type or unsupported field");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> integrity(DataIntegrityViolationException e) {
        LOG.warn("Database constraint rejected a request", e);
        return error(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID", "Request violates a database constraint");
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<?> unknownPath(Exception e) {
        return error(HttpStatus.NOT_FOUND, "PATH_NOT_FOUND", "Endpoint does not exist");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<?> wrongMethod(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(e.getHeaders()).body(Map.of("error", "METHOD_NOT_ALLOWED",
                        "message", "HTTP method not supported for this endpoint"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<?> badContentType(HttpMediaTypeNotSupportedException e) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "BODY_NOT_VALID", "Use application/json");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> unexpected(Exception e) {
        LOG.error("Unexpected server error", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER_ERROR", "Unexpected server error; try again later");
    }

    private ResponseEntity<?> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(Map.of("error", code, "message", message));
    }
}
