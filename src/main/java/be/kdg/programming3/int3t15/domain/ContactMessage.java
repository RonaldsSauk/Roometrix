package be.kdg.programming3.int3t15.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Domain class representing a contact form submission.
 * Used to store and transfer contact message data.
 *
 * @author Roometrix Team
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactMessage {
    
    private String fullName;
    private String email;
    private String subject;
    private String message;
    private LocalDateTime submittedAt;
    
    /**
     * Creates a new ContactMessage with the current timestamp.
     *
     * @param fullName the sender's full name
     * @param email the sender's email address
     * @param subject the subject of the message
     * @param message the message content
     */
    public ContactMessage(String fullName, String email, String subject, String message) {
        this.fullName = fullName;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.submittedAt = LocalDateTime.now();
    }
}

