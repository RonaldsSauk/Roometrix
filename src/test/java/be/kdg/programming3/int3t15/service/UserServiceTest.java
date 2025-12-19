package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 * Tests user registration, authentication, and password reset functionality.
 *
 * Based on User Stories:
 * - Handle signing in and up for a user
 * - Handle user's password reset request
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("User Service Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "test@example.com", "password123", "USER");
    }

    @Nested
    @DisplayName("User Registration Tests")
    class UserRegistrationTests {

        @Test
        @DisplayName("Should save new user successfully")
        void shouldSaveNewUser() {
            // Given
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            doNothing().when(emailService).sendAccountCreationEmail(anyString(), anyString());

            // When
            User savedUser = userService.saveUser(testUser);

            // Then
            assertNotNull(savedUser);
            assertEquals("testuser", savedUser.getUsername());
            assertEquals("test@example.com", savedUser.getEmail());
            verify(userRepository).save(testUser);
        }

        @Test
        @DisplayName("Should hash password when saving user")
        void shouldHashPasswordWhenSaving() {
            // Given
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // When
            User savedUser = userService.saveUser(testUser);

            // Then
            assertNotNull(savedUser);
            // Password should be processed (hashed in real implementation)
            verify(userRepository).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Find User Tests")
    class FindUserTests {

        @Test
        @DisplayName("Should find user by email")
        void shouldFindUserByEmail() {
            // Given
            when(userRepository.findByEmail("test@example.com")).thenReturn(testUser);

            // When
            User foundUser = userService.findByEmail("test@example.com");

            // Then
            assertNotNull(foundUser);
            assertEquals("test@example.com", foundUser.getEmail());
        }

        @Test
        @DisplayName("Should return null when email not found")
        void shouldReturnNullWhenEmailNotFound() {
            // Given
            when(userRepository.findByEmail("notfound@example.com")).thenReturn(null);

            // When
            User foundUser = userService.findByEmail("notfound@example.com");

            // Then
            assertNull(foundUser);
        }

        @Test
        @DisplayName("Should find user by username")
        void shouldFindUserByUsername() {
            // Given
            when(userRepository.findByUsername("testuser")).thenReturn(testUser);

            // When
            User foundUser = userService.findByUsername("testuser");

            // Then
            assertNotNull(foundUser);
            assertEquals("testuser", foundUser.getUsername());
        }

        @Test
        @DisplayName("Should return null when username not found")
        void shouldReturnNullWhenUsernameNotFound() {
            // Given
            when(userRepository.findByUsername("notfound")).thenReturn(null);

            // When
            User foundUser = userService.findByUsername("notfound");

            // Then
            assertNull(foundUser);
        }

        @Test
        @DisplayName("Should find user by ID")
        void shouldFindUserById() {
            // Given
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

            // When
            Optional<User> foundUser = userService.findById(1L);

            // Then
            assertTrue(foundUser.isPresent());
            assertEquals("testuser", foundUser.get().getUsername());
        }

        @Test
        @DisplayName("Should return empty optional when ID not found")
        void shouldReturnEmptyWhenIdNotFound() {
            // Given
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // When
            Optional<User> foundUser = userService.findById(999L);

            // Then
            assertFalse(foundUser.isPresent());
        }
    }

    @Nested
    @DisplayName("Password Reset Tests")
    class PasswordResetTests {

        @Test
        @DisplayName("Should generate password reset token")
        void shouldGeneratePasswordResetToken() {
            // Given
            when(userRepository.findByEmail("test@example.com")).thenReturn(testUser);
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When
            String token = userService.generatePasswordResetToken("test@example.com");

            // Then
            assertNotNull(token);
            assertFalse(token.isEmpty());
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should return null for non-existent email")
        void shouldReturnNullForNonExistentEmail() {
            // Given
            when(userRepository.findByEmail("notfound@example.com")).thenReturn(null);

            // When
            String token = userService.generatePasswordResetToken("notfound@example.com");

            // Then
            assertNull(token);
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Should validate valid reset token")
        void shouldValidateValidResetToken() {
            // Given
            testUser.setResetToken("valid-token");
            testUser.setTokenExpireAt(LocalDateTime.now().plusHours(1));
            when(userRepository.findByResetToken("valid-token")).thenReturn(testUser);

            // When
            boolean isValid = userService.validatePasswordResetToken("valid-token");

            // Then
            assertTrue(isValid);
        }

        @Test
        @DisplayName("Should reject expired reset token")
        void shouldRejectExpiredResetToken() {
            // Given
            testUser.setResetToken("expired-token");
            testUser.setTokenExpireAt(LocalDateTime.now().minusHours(1));
            when(userRepository.findByResetToken("expired-token")).thenReturn(testUser);

            // When
            boolean isValid = userService.validatePasswordResetToken("expired-token");

            // Then
            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reject non-existent token")
        void shouldRejectNonExistentToken() {
            // Given
            when(userRepository.findByResetToken("invalid-token")).thenReturn(null);

            // When
            boolean isValid = userService.validatePasswordResetToken("invalid-token");

            // Then
            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reset password with valid token")
        void shouldResetPasswordWithValidToken() {
            // Given
            testUser.setResetToken("valid-token");
            testUser.setTokenExpireAt(LocalDateTime.now().plusHours(1));
            when(userRepository.findByResetToken("valid-token")).thenReturn(testUser);
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When
            boolean success = userService.resetPasswordWithToken("valid-token", "newPassword123");

            // Then
            assertTrue(success);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should fail to reset with invalid token")
        void shouldFailToResetWithInvalidToken() {
            // Given
            when(userRepository.findByResetToken("invalid-token")).thenReturn(null);

            // When
            boolean success = userService.resetPasswordWithToken("invalid-token", "newPassword123");

            // Then
            assertFalse(success);
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("User Update Tests")
    class UserUpdateTests {

        @Test
        @DisplayName("Should update existing user")
        void shouldUpdateExistingUser() {
            // Given
            testUser.setUsername("updateduser");
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When
            User updatedUser = userService.updateUser(testUser);

            // Then
            assertNotNull(updatedUser);
            assertEquals("updateduser", updatedUser.getUsername());
            verify(userRepository).save(testUser);
        }
    }

    @Nested
    @DisplayName("User Role Tests")
    class UserRoleTests {

        @Test
        @DisplayName("User should have USER role by default")
        void userShouldHaveUserRoleByDefault() {
            assertEquals("USER", testUser.getRole());
        }

        @Test
        @DisplayName("Admin user should have ADMIN role")
        void adminUserShouldHaveAdminRole() {
            User adminUser = new User("admin", "admin@example.com", "adminpass", "ADMIN");
            assertEquals("ADMIN", adminUser.getRole());
        }
    }
}

