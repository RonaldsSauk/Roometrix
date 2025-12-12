package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when user authentication fails.
 * This includes invalid credentials, locked accounts, etc.
 *
 */
public class AuthenticationException extends RuntimeException {

    private final String email;
    private final AuthFailureReason reason;

    public enum AuthFailureReason {
        INVALID_CREDENTIALS("Invalid email or password"),
        ACCOUNT_LOCKED("Account is temporarily locked due to too many failed attempts"),
        ACCOUNT_DISABLED("Account has been disabled"),
        EMAIL_NOT_VERIFIED("Email address has not been verified"),
        SESSION_EXPIRED("Session has expired, please login again");

        private final String message;

        AuthFailureReason(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public AuthenticationException(String email, AuthFailureReason reason) {
        super(reason.getMessage());
        this.email = email;
        this.reason = reason;
    }

    public AuthenticationException(String message) {
        super(message);
        this.email = null;
        this.reason = null;
    }

    public String getEmail() {
        return email;
    }

    public AuthFailureReason getReason() {
        return reason;
    }
}

