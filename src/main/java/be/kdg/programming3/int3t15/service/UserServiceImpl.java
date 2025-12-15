package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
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
public class UserServiceImpl implements UserService {

    /**
     * Repository for user data persistence operations.
     */
    private final UserRepository userRepository;
    /**
     * Password encoder for secure password hashing.
     * Currently not used for development purposes.
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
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
     * @throws DataIntegrityViolationException if email or username already exists
     */
    @Override
    public User saveUser(User user) {
        //for development purposes only
        //user.setPassword(user.getPassword());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public String generatePasswordResetToken(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) return null;

        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setTokenExpireAt(LocalDateTime.now().plusHours(24));

        userRepository.save(user);
        return token;
    }

    @Override
    public boolean validatePasswordResetToken(String token) {
        User user = userRepository.findByResetToken(token);

        if (user == null) return false;
        if (user.getTokenExpireAt() == null) return false;

        return user.getTokenExpireAt().isAfter(LocalDateTime.now());
    }

    @Override
    public boolean resetPasswordWithToken(String token, String newPassword) {
        User user = userRepository.findByResetToken(token);

        if (user == null) return false;
        if (user.getTokenExpireAt() == null) return false;
        if (user.getTokenExpireAt().isBefore(LocalDateTime.now())) return false;

        // no hashing yet
        user.setPassword(newPassword);

        // clear token after use
        user.setResetToken(null);
        user.setTokenExpireAt(null);

        userRepository.save(user);
        return true;
    }

    @Override
    public User findByResetToken(String token) {
        return userRepository.findByResetToken(token);
    }
    /**
     * {@inheritDoc}
     *
     * <p>Updates an existing user's information in the database.
     * Note: This does NOT update the password. Use a separate method for password changes.
     *
     * @param user the user entity with updated information
     * @return the updated user entity
     */
    @Override
    public User updateUser(User user) {
        return userRepository.save(user);
    }
}
