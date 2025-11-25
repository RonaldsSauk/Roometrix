package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.User;

/**
 * Service interface for managing user operations including registration,
 * authentication, and password reset functionality.
 *
 * @author Roometrix Development Team
 * @version 1.1 (Modified to add email functionality)
 * @since 2025-01-25
 */
public interface UserService {
    /**
     * Saves a new user to the database and sends a welcome email.
     * 
     * @param user the user entity to save
     * @return the saved user entity with generated ID
     */
    User saveUser(User user);
    
    /**
     * Finds a user by their email address.
     * 
     * @param email the email address to search for
     * @return the user entity if found, null otherwise
     */
    User findByEmail(String email);
    
    /**
     * Finds a user by their username.
     * 
     * @param username the username to search for
     * @return the user entity if found, null otherwise
     */
    User findByUsername(String username);
    
    /**
     * Generates a unique password reset token and sends it via email.
     * The token is a UUID that can be used for password reset verification.
     * 
     * @param email the email address of the user requesting password reset
     * @return the generated reset token (UUID) if user exists, null otherwise
     */
    String generatePasswordResetToken(String email);
    
    /**
     * Resets the password for a user identified by email.
     * 
     * @param email the email address of the user
     * @param newPassword the new password (plain text, will be encoded in production)
     * @return true if password was reset successfully, false if user not found
     */
    boolean resetPassword(String email, String newPassword);
}
