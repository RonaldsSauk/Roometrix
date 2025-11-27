package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/***
 * Old controller used to test first email functionality.
 */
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

//        String token = userService.generatePasswordResetToken(email);
//
//        if (token != null) {
//            response.put("message", "Password reset email sent successfully. Please check your email.");
//            response.put("status", "success");
//            log.info("Password reset requested for email: {}", email);
//            return ResponseEntity.ok(response);
//        } else {
//            response.put("message", "Email address not found.");
//            response.put("status", "error");
//            log.warn("Password reset failed - email not found: {}", email);
//            return ResponseEntity.badRequest().body(response);
//        }
        return null;
    }

    /**
     * Displays the password reset form with the token pre-filled.
     * Validates the token before showing the form.
     *
     * <p>Endpoint: {@code GET /password/reset?token={token}}
     *
     * @param token the password reset token from the email link
     * @param model Spring MVC model for passing data to the view
     * @return the password-reset.html template
     */
    @GetMapping("/reset")
    public String showResetForm(@RequestParam String token, Model model) {
//        if (!userService.validatePasswordResetToken(token)) {
//            model.addAttribute("error", "Invalid or expired password reset link.");
//            log.warn("Invalid or expired token attempted: {}", token);
//            return "auth/password-reset";
//        }
//
//        User user = userService.findByPasswordResetToken(token);
//        model.addAttribute("token", token);
//        model.addAttribute("email", user.getEmail());
        return "auth/password-reset";
    }

    /**
     * Resets the user's password with token validation.
     * Validates the password reset token before allowing password change.
     *
     * <p>Endpoint: {@code POST /password/reset}
     *
     * @param token the password reset token
     * @param email the email address of the user
     * @param newPassword the new password (plain text, will be encoded in production)
     * @param confirmPassword confirmation of the new password
     * @param model Spring MVC model for passing messages to the view
     * @return the password-reset.html template with success/error message
     */
    @PostMapping("/reset")
    public String resetPassword(
            @RequestParam String token,
            @RequestParam String email,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Model model) {

        // Validate passwords match
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("token", token);
            model.addAttribute("email", email);
            log.warn("Password reset failed - passwords don't match for email: {}", email);
            return "auth/password-reset";
        }

        // Reset password with token validation
//        boolean success = userService.resetPasswordWithToken(token, newPassword);
//
//        if (success) {
//            model.addAttribute("success", "Password reset successfully. You can now log in with your new password.");
//            log.info("Password reset successfully for email: {}", email);
//        } else {
//            model.addAttribute("error", "Password reset failed. The link may have expired.");
//            model.addAttribute("token", token);
//            model.addAttribute("email", email);
//            log.error("Password reset failed for email: {}", email);
//        }

        return "auth/password-reset";
    }
}

