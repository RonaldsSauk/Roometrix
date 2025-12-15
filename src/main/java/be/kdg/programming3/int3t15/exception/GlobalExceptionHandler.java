package be.kdg.programming3.int3t15.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception handler for the application.
 * Handles both API (JSON) and web (redirect) responses based on request type.
 *
 * @author Roometrix Team
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handle ResourceNotFoundException - 404 Not Found
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found: {} - {}", ex.getResourceType(), ex.getResourceId());
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Handle AuthenticationException - 401 Unauthorized
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        log.warn("Authentication failed for user: {} - Reason: {}", ex.getEmail(), ex.getReason());
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Handle UnauthorizedAccessException - 403 Forbidden
     */
    @ExceptionHandler(UnauthorizedAccessException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleUnauthorizedAccess(UnauthorizedAccessException ex, HttpServletRequest request) {
        log.warn("Unauthorized access attempt: User {} tried to access {} {}",
                ex.getUserId(), ex.getResourceType(), ex.getResourceId());
        return buildErrorResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Handle DeviceRegistrationException - 400 Bad Request
     */
    @ExceptionHandler(DeviceRegistrationException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleDeviceRegistration(DeviceRegistrationException ex, HttpServletRequest request) {
        log.warn("Device registration failed: Serial={}, DeviceId={}, Reason={}",
                ex.getSerialNumber(), ex.getDeviceId(), ex.getReason());

        Map<String, Object> body = buildErrorBody(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
        if (ex.getReason() != null) {
            body.put("reason", ex.getReason().name());
        }
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle SubscriptionException - 400 Bad Request
     */
    @ExceptionHandler(SubscriptionException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleSubscriptionException(SubscriptionException ex, HttpServletRequest request) {
        log.warn("Subscription operation failed: UserId={}, PlanId={}, Reason={}",
                ex.getUserId(), ex.getPlanId(), ex.getReason());

        Map<String, Object> body = buildErrorBody(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
        if (ex.getReason() != null) {
            body.put("reason", ex.getReason().name());
        }
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle FeatureAccessDeniedException - 403 Forbidden (redirect to upgrade page for web requests)
     */
    @ExceptionHandler(FeatureAccessDeniedException.class)
    public Object handleFeatureAccessDenied(FeatureAccessDeniedException ex, HttpServletRequest request) {
        log.warn("Feature access denied: feature={}, user={}", ex.getFeatureName(), ex.getUserId());

        // Check if this is an API request
        String acceptHeader = request.getHeader("Accept");
        boolean isApiRequest = acceptHeader != null && acceptHeader.contains("application/json");

        if (isApiRequest) {
            Map<String, Object> body = buildErrorBody(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI());
            body.put("featureName", ex.getFeatureName());
            body.put("requiredPlan", ex.getRequiredPlan());
            return new ResponseEntity<>(body, HttpStatus.FORBIDDEN);
        }

        // For web requests, redirect to access denied page
        return "redirect:/access-denied?feature=" + ex.getFeatureName();
    }

    /**
     * Handle DeviceLimitExceededException - 400 Bad Request
     */
    @ExceptionHandler(DeviceLimitExceededException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleDeviceLimitExceeded(DeviceLimitExceededException ex, HttpServletRequest request) {
        log.warn("Device limit exceeded: current={}, max={}",
                ex.getCurrentDeviceCount(), ex.getMaxAllowedDevices());

        Map<String, Object> body = buildErrorBody(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
        body.put("currentDeviceCount", ex.getCurrentDeviceCount());
        body.put("maxAllowedDevices", ex.getMaxAllowedDevices());
        body.put("devicesToRemove", ex.getDevicesToRemove());
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle ValidationException - 400 Bad Request
     */
    @ExceptionHandler(ValidationException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleValidationException(ValidationException ex, HttpServletRequest request) {
        log.warn("Validation failed: field={}, value={}", ex.getField(), ex.getRejectedValue());

        Map<String, Object> body = buildErrorBody(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
        if (ex.getField() != null) {
            body.put("field", ex.getField());
            body.put("rejectedValue", ex.getRejectedValue());
        }
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle SensorDataException - 400 Bad Request or 503 Service Unavailable
     */
    @ExceptionHandler(SensorDataException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleSensorDataException(SensorDataException ex, HttpServletRequest request) {
        log.warn("Sensor data error: deviceId={}, reason={}", ex.getDeviceId(), ex.getReason());

        HttpStatus status = ex.getReason() == SensorDataException.SensorDataFailureReason.DEVICE_OFFLINE
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.BAD_REQUEST;

        Map<String, Object> body = buildErrorBody(status, ex.getMessage(), request.getRequestURI());
        if (ex.getDeviceId() != null) {
            body.put("deviceId", ex.getDeviceId());
        }
        if (ex.getReason() != null) {
            body.put("reason", ex.getReason().name());
        }
        return new ResponseEntity<>(body, status);
    }

    /**
     * Handle NoResourceFoundException - 404 for static resources (suppress favicon.ico warnings)
     */
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleNoResourceFound(
            org.springframework.web.servlet.resource.NoResourceFoundException ex,
            HttpServletRequest request) {
        String path = request.getRequestURI();

        // Don't log warnings for common missing resources
        if (!path.contains("favicon") && !path.contains(".map")) {
            log.warn("Static resource not found: {}", path);
        }

        return buildErrorResponse(HttpStatus.NOT_FOUND, "Resource not found: " + path, path);
    }

    /**
     * Handle EmailSendingException - 503 Service Unavailable
     */
    @ExceptionHandler(EmailSendingException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleEmailSendingException(EmailSendingException ex, HttpServletRequest request) {
        log.error("Email sending failed: recipient={}, subject={}", ex.getRecipientEmail(), ex.getSubject(), ex);
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE,
                "Failed to send email. Please try again later.", request.getRequestURI());
    }

    /**
     * Handle generic exceptions - 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.", request.getRequestURI());
    }

    // ==================== HELPER METHODS ====================

    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message, String path) {
        return new ResponseEntity<>(buildErrorBody(status, message, path), status);
    }

    private Map<String, Object> buildErrorBody(HttpStatus status, String message, String path) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", path);
        return body;
    }
}

