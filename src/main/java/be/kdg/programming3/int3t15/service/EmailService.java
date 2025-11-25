package be.kdg.programming3.int3t15.service;

/**
 * Service interface for sending emails to users.
 * Provides methods for sending account-related emails such as
 * welcome emails and password reset notifications.
 *
 * @author Paweł Ryfiak
 */
public interface EmailService {
    
    /**
     * Sends a welcome email to a newly registered user.
     * The email contains a personalized greeting and account confirmation.
     *
     * @param to the recipient's email address
     * @param username the username of the newly created account
     * @throws IllegalArgumentException if email or username is null or empty
     */
    void sendAccountCreationEmail(String to, String username);
    
    /**
     * Sends a password reset email with a unique token to the user.
     * The email contains instructions for resetting the password and the reset token.
     *
     * @param to the recipient's email address
     * @param username the username associated with the account
     * @param resetToken the unique token for password reset verification
     * @throws IllegalArgumentException if any parameter is null or empty
     */
    void sendPasswordResetEmail(String to, String username, String resetToken);
}

