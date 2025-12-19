package be.kdg.programming3.int3t15.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for User domain entity.
 */
@DisplayName("User Entity Tests")
class UserTest {

    @Nested
    @DisplayName("User Creation Tests")
    class UserCreationTests {

        @Test
        @DisplayName("Should create user with all required fields")
        void shouldCreateUserWithAllFields() {
            User user = new User("testuser", "test@example.com", "password123", "USER");

            assertEquals("testuser", user.getUsername());
            assertEquals("test@example.com", user.getEmail());
            assertEquals("password123", user.getPassword());
            assertEquals("USER", user.getRole());
        }

        @Test
        @DisplayName("Should create user with default constructor")
        void shouldCreateUserWithDefaultConstructor() {
            User user = new User();

            assertNull(user.getUsername());
            assertNull(user.getEmail());
            assertNull(user.getPassword());
        }
    }

    @Nested
    @DisplayName("User Setters Tests")
    class UserSettersTests {

        @Test
        @DisplayName("Should update username")
        void shouldUpdateUsername() {
            User user = new User("oldname", "test@example.com", "password", "USER");
            user.setUsername("newname");

            assertEquals("newname", user.getUsername());
        }

        @Test
        @DisplayName("Should update email")
        void shouldUpdateEmail() {
            User user = new User("testuser", "old@example.com", "password", "USER");
            user.setEmail("new@example.com");

            assertEquals("new@example.com", user.getEmail());
        }

        @Test
        @DisplayName("Should update password")
        void shouldUpdatePassword() {
            User user = new User("testuser", "test@example.com", "oldpassword", "USER");
            user.setPassword("newpassword");

            assertEquals("newpassword", user.getPassword());
        }

        @Test
        @DisplayName("Should update role")
        void shouldUpdateRole() {
            User user = new User("testuser", "test@example.com", "password", "USER");
            user.setRole("ADMIN");

            assertEquals("ADMIN", user.getRole());
        }
    }

    @Nested
    @DisplayName("Password Reset Token Tests")
    class PasswordResetTokenTests {

        @Test
        @DisplayName("Should set and get reset token")
        void shouldSetAndGetResetToken() {
            User user = new User("testuser", "test@example.com", "password", "USER");
            user.setResetToken("test-token-123");

            assertEquals("test-token-123", user.getResetToken());
        }

        @Test
        @DisplayName("Should set and get token expiration")
        void shouldSetAndGetTokenExpiration() {
            User user = new User("testuser", "test@example.com", "password", "USER");
            LocalDateTime expireAt = LocalDateTime.now().plusHours(1);
            user.setTokenExpireAt(expireAt);

            assertEquals(expireAt, user.getTokenExpireAt());
        }

        @Test
        @DisplayName("Token should be clearable")
        void tokenShouldBeClearable() {
            User user = new User("testuser", "test@example.com", "password", "USER");
            user.setResetToken("test-token");
            user.setResetToken(null);

            assertNull(user.getResetToken());
        }
    }
}

