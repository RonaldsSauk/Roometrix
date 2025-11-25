package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/password")
public class PasswordResetController {

    private final UserService userService;

    public PasswordResetController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Handles password reset requests by generating a unique token and sending it via email.
     * 
     * <p>Endpoint: {@code POST /password/reset-request?email={email}}
     * 
     * <p>Response format:
     * <pre>
     * Success: HTTP 200
     * {
     *   "message": "Password reset email sent successfully. Please check your email.",
     *   "status": "success"
     * }
     * 
     * Failure: HTTP 400
     * {
     *   "message": "Email address not found.",
     *   "status": "error"
     * }
     * </pre>
     * 
     * <p><b>Example usage with curl:</b>
     * <pre>
     * curl -X POST "http://localhost:80/password/reset-request?email=user{@literal @}example.com"
     * </pre>
     * 
     * @param email the email address of the user requesting password reset
     * @return ResponseEntity with JSON body containing status and message
     */
    @PostMapping("/reset-request")
    @ResponseBody
    public ResponseEntity<Map<String, String>> requestPasswordReset(@RequestParam String email) {
        Map<String, String> response = new HashMap<>();

        String token = userService.generatePasswordResetToken(email);

        if (token != null) {
            response.put("message", "Password reset email sent successfully. Please check your email.");
            response.put("status", "success");
            log.info("Password reset requested for email: {}", email);
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Email address not found.");
            response.put("status", "error");
            log.warn("Password reset failed - email not found: {}", email);
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Resets the user's password to a new value.
     *
     * <p>Endpoint: {@code POST /password/reset?email={email}&newPassword={password}}
     *
     * <p><b>Note:</b> Token validation is not yet implemented. This endpoint
     * currently resets the password without verifying the reset token.
     *
     * <p>Response format:
     * <pre>
     * Success: HTTP 200
     * {
     *   "message": "Password reset successfully.",
     *   "status": "success"
     * }
     *
     * Failure: HTTP 400
     * {
     *   "message": "Password reset failed. Please try again.",
     *   "status": "error"
     * }
     * </pre>
     *
     * <p><b>Example usage with curl:</b>
     * <pre>
     * curl -X POST "http://localhost:80/password/reset?email=user{@literal @}example.com&amp;newPassword=newPass123"
     * </pre>
     *
     * <p><b>Future Enhancement:</b> Add token parameter and validate it before
     * allowing password reset for security.
     *
     * @param email the email address of the user
     * @param newPassword the new password (plain text, will be encoded in production)
     * @return ResponseEntity with JSON body containing status and message
     */
    @PostMapping("/reset")
    @ResponseBody
    public ResponseEntity<Map<String, String>> resetPassword(
            @RequestParam String email,
            @RequestParam String newPassword) {

        Map<String, String> response = new HashMap<>();

        boolean success = userService.resetPassword(email, newPassword);

        if (success) {
            response.put("message", "Password reset successfully.");
            response.put("status", "success");
            log.info("Password reset successfully for email: {}", email);
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Password reset failed. Please try again.");
            response.put("status", "error");
            log.error("Password reset failed for email: {}", email);
            return ResponseEntity.badRequest().body(response);
        }
    }
}

