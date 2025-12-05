package be.kdg.programming3.int3t15.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginAttemptServiceImpl implements LoginAttemptService{

    private static final int MAX_ATTEMPTS = 5;
    private static final int BLOCK_MINUTES = 1;

    private final Map<String, Integer> attempts = new HashMap<>();
    private final Map<String, LocalDateTime> blockedUntil = new HashMap<>();

    public boolean isBlocked(String ip) {
        if (!blockedUntil.containsKey(ip)) return false;

        LocalDateTime unblockTime = blockedUntil.get(ip);

        if (unblockTime.isBefore(LocalDateTime.now())) {
            blockedUntil.remove(ip);
            attempts.remove(ip);
            return false;
        }

        return true;
    }

    public void recordFailedAttempt(String ip) {
        int newCount = attempts.getOrDefault(ip, 0) + 1;
        attempts.put(ip, newCount);

        if (newCount >= MAX_ATTEMPTS) {
            blockedUntil.put(ip, LocalDateTime.now().plusMinutes(BLOCK_MINUTES));
        }
    }

    public void recordSuccess(String ip) {
        attempts.remove(ip);
        blockedUntil.remove(ip);
    }

    public long getMinutesLeft(String ip) {
        if (!blockedUntil.containsKey(ip)) return 0;
        return Duration.between(LocalDateTime.now(), blockedUntil.get(ip))
                .toMinutes();
    }
}
