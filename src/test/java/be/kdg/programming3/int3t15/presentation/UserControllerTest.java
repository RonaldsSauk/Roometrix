package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.EmailService;
import be.kdg.programming3.int3t15.service.LoginAttemptServiceImpl;
import be.kdg.programming3.int3t15.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for UserController.
 * Tests web authentication endpoints.
 *
 * Based on User Stories:
 * - Handle signing in and up for a user
 * - Check for correct user's input in textfields
 * - Block an IP for few minutes after several unsuccessful login attempts
 */
@WebMvcTest(UserController.class)
@DisplayName("User Controller Tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private EmailService emailService;

    @MockBean
    private LoginAttemptServiceImpl loginAttemptService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "test@example.com", "password123", "USER");
    }

    @Nested
    @DisplayName("Registration Endpoint Tests")
    class RegistrationTests {

        @Test
        @DisplayName("Should show registration form")
        @WithMockUser
        void shouldShowRegistrationForm() throws Exception {
            mockMvc.perform(get("/register"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/register"))
                    .andExpect(model().attributeExists("user"));
        }

        @Test
        @DisplayName("Should register new user successfully")
        @WithMockUser
        void shouldRegisterNewUserSuccessfully() throws Exception {
            // Given
            when(userService.findByEmail(anyString())).thenReturn(null);
            when(userService.findByUsername(anyString())).thenReturn(null);
            when(userService.saveUser(any(User.class))).thenReturn(testUser);
            doNothing().when(emailService).sendAccountCreationEmail(anyString(), anyString());

            // When & Then
            mockMvc.perform(post("/register")
                            .with(csrf())
                            .param("username", "newuser")
                            .param("email", "new@example.com")
                            .param("password", "password123")
                            .param("role", "USER"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/pages/realtime-panel"));

            verify(userService).saveUser(any(User.class));
        }

        @Test
        @DisplayName("Should reject duplicate email")
        @WithMockUser
        void shouldRejectDuplicateEmail() throws Exception {
            // Given
            when(userService.findByEmail("existing@example.com")).thenReturn(testUser);

            // When & Then
            mockMvc.perform(post("/register")
                            .with(csrf())
                            .param("username", "newuser")
                            .param("email", "existing@example.com")
                            .param("password", "password123")
                            .param("role", "USER"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/register"))
                    .andExpect(model().attributeExists("emailError"));
        }

        @Test
        @DisplayName("Should reject duplicate username")
        @WithMockUser
        void shouldRejectDuplicateUsername() throws Exception {
            // Given
            when(userService.findByEmail(anyString())).thenReturn(null);
            when(userService.findByUsername("existinguser")).thenReturn(testUser);

            // When & Then
            mockMvc.perform(post("/register")
                            .with(csrf())
                            .param("username", "existinguser")
                            .param("email", "new@example.com")
                            .param("password", "password123")
                            .param("role", "USER"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/register"))
                    .andExpect(model().attributeExists("usernameError"));
        }
    }

    @Nested
    @DisplayName("Login Endpoint Tests")
    class LoginTests {

        @Test
        @DisplayName("Should show login form")
        @WithMockUser
        void shouldShowLoginForm() throws Exception {
            mockMvc.perform(get("/login"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/login"));
        }

        @Test
        @DisplayName("Should login user successfully")
        @WithMockUser
        void shouldLoginUserSuccessfully() throws Exception {
            // Given
            when(loginAttemptService.isBlocked(anyString())).thenReturn(false);
            when(userService.findByEmail("test@example.com")).thenReturn(testUser);

            // When & Then
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("email", "test@example.com")
                            .param("password", "password123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/pages/realtime-panel"));

            verify(loginAttemptService).recordSuccess(anyString());
        }

        @Test
        @DisplayName("Should redirect admin to admin dashboard")
        @WithMockUser
        void shouldRedirectAdminToAdminDashboard() throws Exception {
            // Given
            User adminUser = new User("admin", "admin@example.com", "adminpass", "ADMIN");
            when(loginAttemptService.isBlocked(anyString())).thenReturn(false);
            when(userService.findByEmail("admin@example.com")).thenReturn(adminUser);

            // When & Then
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("email", "admin@example.com")
                            .param("password", "adminpass"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/admin/dashboard"));
        }

        @Test
        @DisplayName("Should reject invalid password")
        @WithMockUser
        void shouldRejectInvalidPassword() throws Exception {
            // Given
            when(loginAttemptService.isBlocked(anyString())).thenReturn(false);
            when(userService.findByEmail("test@example.com")).thenReturn(testUser);

            // When & Then
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("email", "test@example.com")
                            .param("password", "wrongpassword"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/login"))
                    .andExpect(model().attributeExists("loginError"));

            verify(loginAttemptService).recordFailedAttempt(anyString());
        }

        @Test
        @DisplayName("Should reject non-existent user")
        @WithMockUser
        void shouldRejectNonExistentUser() throws Exception {
            // Given
            when(loginAttemptService.isBlocked(anyString())).thenReturn(false);
            when(userService.findByEmail("nonexistent@example.com")).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("email", "nonexistent@example.com")
                            .param("password", "anypassword"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/login"))
                    .andExpect(model().attributeExists("loginError"));
        }

        @Test
        @DisplayName("Should block login for blocked IP")
        @WithMockUser
        void shouldBlockLoginForBlockedIp() throws Exception {
            // Given
            when(loginAttemptService.isBlocked(anyString())).thenReturn(true);
            when(loginAttemptService.getMinutesLeft(anyString())).thenReturn(5L);

            // When & Then
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("email", "test@example.com")
                            .param("password", "password123"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/login"))
                    .andExpect(model().attributeExists("loginError"));

            verify(userService, never()).findByEmail(anyString());
        }
    }

    @Nested
    @DisplayName("Logout Tests")
    class LogoutTests {

        @Test
        @DisplayName("Should logout user and redirect to login")
        @WithMockUser
        void shouldLogoutUser() throws Exception {
            mockMvc.perform(get("/logout"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Nested
    @DisplayName("Index/Dashboard Access Tests")
    class IndexAccessTests {

        @Test
        @DisplayName("Should redirect to login if not authenticated")
        @WithMockUser
        void shouldRedirectToLoginIfNotAuthenticated() throws Exception {
            mockMvc.perform(get("/index"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }
}

