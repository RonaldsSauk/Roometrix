package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implementation of the UserService interface.
 * Handles user management operations including registration with email notifications,
 * authentication, and password reset functionality.
 *
 * <p>This implementation integrates email functionality to:
 * <ul>
 *   <li>Send welcome emails upon user registration</li>
 *   <li>Send password reset tokens via email</li>
 * </ul>
 *
 * <p><b>Note:</b> Password encoding is currently disabled for development purposes.
 * In production, uncomment the BCryptPasswordEncoder usage for security.
 *
 * @see UserService
 * @see EmailService
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    /**
     * Repository for user data persistence operations.
     */
    private final UserRepository userRepository;

    /**
     * Service for sending emails to users.
     */
    private final EmailService emailService;

    /**
     * Password encoder for secure password hashing.
     * Currently not used for development purposes.
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Constructs a UserServiceImpl with required dependencies.
     *
     * @param userRepository the repository for user data operations
     * @param emailService the service for sending emails to users
     */
    public UserServiceImpl(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /**
     * {@inheritDoc}
     *
     * <p>After saving the user to the database, automatically sends a welcome email
     * to the user's registered email address.
     *
     * <p><b>Development Note:</b> Password encoding is disabled for development.
     * In production, the password should be encoded using BCryptPasswordEncoder.
     *
     * @param user the user entity to save (must have valid email and username)
     * @return the saved user entity with generated ID
     * @throws org.springframework.dao.DataIntegrityViolationException if email or username already exists
     */
    @Override
    public User saveUser(User user) {
//        for development purposes only
        user.setPassword(user.getPassword());
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);

        // Send account creation email
        emailService.sendAccountCreationEmail(savedUser.getEmail(), savedUser.getUsername());

        return savedUser;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Generates a unique UUID token and sends it to the user via email.
     * The token can be used to verify the password reset request.
     *
     * <p><b>Future Enhancement:</b> Store the token in database with expiration time
     * for validation before allowing password reset.
     *
     * @param email the email address of the user requesting password reset
     * @return the generated UUID token if user exists, null if user not found
     */
    @Override
    public String generatePasswordResetToken(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            log.warn("Password reset requested for non-existent email: {}", email);
            return null;
        }

        // Generate a unique reset token
        String resetToken = UUID.randomUUID().toString();

        // Send password reset email
        emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), resetToken);

        log.info("Password reset token generated for user: {}", user.getUsername());
        return resetToken;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Updates the user's password in the database.
     *
     * <p><b>Development Note:</b> Password encoding is disabled for development.
     * In production, the password should be encoded using BCryptPasswordEncoder.
     *
     * <p><b>Future Enhancement:</b> Validate the reset token before allowing
     * password change to ensure the request is legitimate.
     *
     * @param email the email address of the user
     * @param newPassword the new password in plain text (will be encoded in production)
     * @return true if password was successfully reset, false if user not found
     */
    @Override
    public boolean resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            log.warn("Password reset attempted for non-existent email: {}", email);
            return false;
        }

        // For development purposes only
        user.setPassword(newPassword);
        // user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);
        log.info("Password reset successfully for user: {}", user.getUsername());
        return true;
    }
}
