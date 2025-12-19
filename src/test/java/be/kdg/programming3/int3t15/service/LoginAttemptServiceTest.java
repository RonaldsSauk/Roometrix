package be.kdg.programming3.int3t15.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LoginAttemptService.
 * Tests brute-force protection functionality.
 * 
 * Based on User Story:
 * - Block an IP for few minutes after several unsuccessful login attempts
 */
@DisplayName("Login Attempt Service Tests")
class LoginAttemptServiceTest {

    private LoginAttemptServiceImpl loginAttemptService;

    @BeforeEach
    void setUp() {
        loginAttemptService = new LoginAttemptServiceImpl();
    }

    @Nested
    @DisplayName("IP Blocking Tests")
    class IpBlockingTests {

        @Test
        @DisplayName("New IP should not be blocked")
        void newIpShouldNotBeBlocked() {
            String ip = "192.168.1.1";
            assertFalse(loginAttemptService.isBlocked(ip));
        }

        @Test
        @DisplayName("IP should be blocked after 5 failed attempts")
        void ipShouldBeBlockedAfterMaxAttempts() {
            String ip = "192.168.1.2";
            
            // Make 5 failed attempts (MAX_ATTEMPTS = 5)
            for (int i = 0; i < 5; i++) {
                loginAttemptService.recordFailedAttempt(ip);
            }
            
            assertTrue(loginAttemptService.isBlocked(ip));
        }

        @Test
        @DisplayName("IP should not be blocked after 4 failed attempts")
        void ipShouldNotBeBlockedBeforeMaxAttempts() {
            String ip = "192.168.1.3";
            
            // Make 4 failed attempts (less than MAX_ATTEMPTS)
            for (int i = 0; i < 4; i++) {
                loginAttemptService.recordFailedAttempt(ip);
            }
            
            assertFalse(loginAttemptService.isBlocked(ip));
        }

        @Test
        @DisplayName("Successful login should reset attempt counter")
        void successfulLoginShouldResetCounter() {
            String ip = "192.168.1.4";
            
            // Make 3 failed attempts
            for (int i = 0; i < 3; i++) {
                loginAttemptService.recordFailedAttempt(ip);
            }
            
            // Record success
            loginAttemptService.recordSuccess(ip);
            
            // Should not be blocked after success
            assertFalse(loginAttemptService.isBlocked(ip));
            
            // Counter should be reset, so need 5 more attempts to block
            for (int i = 0; i < 4; i++) {
                loginAttemptService.recordFailedAttempt(ip);
            }
            assertFalse(loginAttemptService.isBlocked(ip));
        }

        @Test
        @DisplayName("Different IPs should be tracked independently")
        void differentIpsShouldBeIndependent() {
            String ip1 = "192.168.1.5";
            String ip2 = "192.168.1.6";
            
            // Block IP1
            for (int i = 0; i < 5; i++) {
                loginAttemptService.recordFailedAttempt(ip1);
            }
            
            // IP1 should be blocked
            assertTrue(loginAttemptService.isBlocked(ip1));
            
            // IP2 should not be affected
            assertFalse(loginAttemptService.isBlocked(ip2));
        }
    }

    @Nested
    @DisplayName("Block Duration Tests")
    class BlockDurationTests {

        @Test
        @DisplayName("Minutes left should be returned for blocked IP")
        void minutesLeftShouldBeReturnedForBlockedIp() {
            String ip = "192.168.1.7";
            
            // Block the IP
            for (int i = 0; i < 5; i++) {
                loginAttemptService.recordFailedAttempt(ip);
            }
            
            // Should have some minutes left (BLOCK_MINUTES = 1)
            long minutesLeft = loginAttemptService.getMinutesLeft(ip);
            assertTrue(minutesLeft >= 0, "Should have non-negative minutes left");
        }

        @Test
        @DisplayName("Minutes left should be 0 for non-blocked IP")
        void minutesLeftShouldBeZeroForNonBlockedIp() {
            String ip = "192.168.1.8";
            
            assertEquals(0, loginAttemptService.getMinutesLeft(ip));
        }

        @Test
        @DisplayName("Success should clear block time")
        void successShouldClearBlockTime() {
            String ip = "192.168.1.9";
            
            // Block the IP
            for (int i = 0; i < 5; i++) {
                loginAttemptService.recordFailedAttempt(ip);
            }
            assertTrue(loginAttemptService.isBlocked(ip));
            
            // Record success (admin override or time passed)
            loginAttemptService.recordSuccess(ip);
            
            // Should no longer be blocked
            assertFalse(loginAttemptService.isBlocked(ip));
            assertEquals(0, loginAttemptService.getMinutesLeft(ip));
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Null IP should not cause errors")
        void nullIpShouldNotCauseErrors() {
            // These operations should handle null gracefully
            assertDoesNotThrow(() -> loginAttemptService.isBlocked(null));
            assertDoesNotThrow(() -> loginAttemptService.recordFailedAttempt(null));
            assertDoesNotThrow(() -> loginAttemptService.recordSuccess(null));
            assertDoesNotThrow(() -> loginAttemptService.getMinutesLeft(null));
        }

        @Test
        @DisplayName("Empty IP should be handled")
        void emptyIpShouldBeHandled() {
            String ip = "";
            assertFalse(loginAttemptService.isBlocked(ip));
        }

        @Test
        @DisplayName("IPv6 addresses should be handled")
        void ipv6AddressesShouldBeHandled() {
            String ipv6 = "2001:0db8:85a3:0000:0000:8a2e:0370:7334";
            
            assertFalse(loginAttemptService.isBlocked(ipv6));
            
            // Block the IPv6 address
            for (int i = 0; i < 5; i++) {
                loginAttemptService.recordFailedAttempt(ipv6);
            }
            
            assertTrue(loginAttemptService.isBlocked(ipv6));
        }
    }
}

