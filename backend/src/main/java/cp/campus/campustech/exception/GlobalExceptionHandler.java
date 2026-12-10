package cp.campus.campustech.exception;

import cp.campus.campustech.dto.ApiErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String INVALID_REQUEST_MESSAGE = "La solicitud contiene datos inválidos.";
    private static final String INTERNAL_ERROR_MESSAGE = "Ocurrió un error interno.";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception, WebRequest request) {
        return respond(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessRuleViolation(
            BusinessRuleException exception, WebRequest request) {
        return respond(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationFailure(
            AuthenticationException exception, WebRequest request) {
        String message = exception instanceof BadCredentialsException
                ? "El correo electrónico o la contraseña son incorrectos."
                : "Inicia sesión para continuar.";
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .body(createError(HttpStatus.UNAUTHORIZED, message, request));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(WebRequest request) {
        return respond(HttpStatus.FORBIDDEN, "No tienes permiso para realizar esta acción.", request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String invalidFields = exception.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getField)
                .distinct()
                .collect(Collectors.joining(", "));
        String message = invalidFields.isEmpty()
                ? INVALID_REQUEST_MESSAGE
                : "Revisa los siguientes campos: " + invalidFields + ".";
        return super.handleExceptionInternal(exception, createError(status, message, request),
                headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String message = switch (status.value()) {
            case 400 -> INVALID_REQUEST_MESSAGE;
            case 404 -> "El recurso solicitado no existe.";
            case 405 -> "El método HTTP no está permitido para esta ruta.";
            case 415 -> "El formato de la solicitud no es compatible.";
            case 500 -> INTERNAL_ERROR_MESSAGE;
            default -> "No fue posible procesar la solicitud.";
        };
        return super.handleExceptionInternal(exception, createError(status, message, request),
                headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception exception, WebRequest request) {
        LOGGER.error("Unhandled API exception", exception);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR_MESSAGE, request);
    }

    private ResponseEntity<ApiErrorResponse> respond(HttpStatus status, String message, WebRequest request) {
        return ResponseEntity.status(status).body(createError(status, message, request));
    }

    private ApiErrorResponse createError(HttpStatusCode status, String message, WebRequest request) {
        HttpStatus standardStatus = HttpStatus.resolve(status.value());
        String error = standardStatus == null ? "HTTP " + status.value() : standardStatus.getReasonPhrase();
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        return new ApiErrorResponse(Instant.now(), status.value(), error, message, path);
    }
}
