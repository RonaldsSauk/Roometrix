package be.kdg.programming3.int3t15;

import be.kdg.programming3.int3t15.service.LoginAttemptService;
import be.kdg.programming3.int3t15.service.PlanService;
import be.kdg.programming3.int3t15.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Integration tests to verify Spring context loads correctly
 * and all required beans are available.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Application Context Integration Tests")
class Int3T15ApplicationTests {

    @Autowired(required = false)
    private UserService userService;

    @Autowired(required = false)
    private PlanService planService;

    @Autowired(required = false)
    private LoginAttemptService loginAttemptService;

    @Test
    @DisplayName("Context loads successfully")
    void contextLoads() {
        // Context loading is verified by the test running
    }

    @Test
    @DisplayName("UserService bean is available")
    void userServiceBeanIsAvailable() {
        assertNotNull(userService, "UserService should be available in the context");
    }

    @Test
    @DisplayName("PlanService bean is available")
    void planServiceBeanIsAvailable() {
        assertNotNull(planService, "PlanService should be available in the context");
    }

    @Test
    @DisplayName("LoginAttemptService bean is available")
    void loginAttemptServiceBeanIsAvailable() {
        assertNotNull(loginAttemptService, "LoginAttemptService should be available in the context");
    }
}

