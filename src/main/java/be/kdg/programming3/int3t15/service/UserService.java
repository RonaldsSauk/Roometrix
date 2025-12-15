package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.User;

/**
 * Service interface for managing user operations including registration,
 * authentication, and password reset functionality.
 *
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
     * Finds a user by their ID.
     *
     * @param id the user ID to search for
     * @return an Optional containing the user if found, empty otherwise
     */
    java.util.Optional<User> findById(Long id);

    String generatePasswordResetToken(String email);
    boolean validatePasswordResetToken(String token);
    boolean resetPasswordWithToken(String token, String newPassword);
    User findByResetToken(String token);
    /**
     * Updates an existing user in the database.
     *
     * @param user the user entity to update
     * @return the updated user entity
     */
    User updateUser(User user);
}
