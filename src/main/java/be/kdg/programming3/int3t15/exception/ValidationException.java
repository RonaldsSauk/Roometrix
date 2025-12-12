package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when input validation fails.
 * Used for form validation, API input validation, etc.
 *
 */
public class ValidationException extends RuntimeException {

    private final String field;
    private final Object rejectedValue;

    public ValidationException(String field, String message, Object rejectedValue) {
        super(String.format("Validation failed for field '%s': %s", field, message));
        this.field = field;
        this.rejectedValue = rejectedValue;
    }

    public ValidationException(String message) {
        super(message);
        this.field = null;
        this.rejectedValue = null;
    }

    public String getField() {
        return field;
    }

    public Object getRejectedValue() {
        return rejectedValue;
    }
}

