package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when email sending fails.
 *
 */
public class EmailSendingException extends RuntimeException {

    private final String recipientEmail;
    private final String subject;

    public EmailSendingException(String recipientEmail, String subject, String message) {
        super(String.format("Failed to send email to %s: %s", recipientEmail, message));
        this.recipientEmail = recipientEmail;
        this.subject = subject;
    }

    public EmailSendingException(String message, Throwable cause) {
        super(message, cause);
        this.recipientEmail = null;
        this.subject = null;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getSubject() {
        return subject;
    }
}

