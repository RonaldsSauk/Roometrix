package be.kdg.programming3.int3t15.service;

/**
 * Service interface for tracking and managing login attempts.
 * Provides brute-force attack protection by blocking IP addresses
 * after a certain number of failed login attempts.
 *
 */
public interface LoginAttemptService {
    /**
     * Checks if the given IP address is currently blocked due to
     * excessive failed login attempts.
     *
     * @param ip the IP address to check
     * @return {@code true} if the IP is blocked, {@code false} otherwise
     */
    boolean isBlocked(String ip);

    /**
     * Records a failed login attempt for the given IP address.
     * After a certain threshold of failed attempts, the IP will be blocked.
     *
     * @param ip the IP address that made the failed login attempt
     */
    void recordFailedAttempt(String ip);

    /**
     * Resets the login attempt counter for the given IP address after a successful login.
     *
     * @param ip the IP address that successfully logged in
     */
    void recordSuccess(String ip);

    /**
     * Gets the minutes left until the IP is unblocked.
     *
     * @param ip the IP address to check
     * @return minutes remaining until unblock, 0 if not blocked
     */
    long getMinutesLeft(String ip);
}
