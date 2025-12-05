package be.kdg.programming3.int3t15.service;

/**
 * Service interface for tracking and managing login attempts.
 * Provides brute-force attack protection by blocking IP addresses
 * after a certain number of failed login attempts.
 *
 * @author Roometrix Team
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
     * Records a successful login for the given IP address.
     * This typically resets the failed attempt counter for the IP.
     *
     * @param ip the IP address that successfully logged in
     */
    void recordSuccess(String ip);

    /**
     * Gets the number of minutes remaining until the block expires
     * for the given IP address.
     *
     * @param ip the IP address to check
     * @return the number of minutes left until the block expires,
     *         or 0 if the IP is not blocked
     */
    long getMinutesLeft(String ip);
}
