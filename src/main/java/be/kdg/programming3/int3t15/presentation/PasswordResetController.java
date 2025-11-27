package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.EmailService;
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
    private final EmailService emailService;

    public PasswordResetController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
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
    public String requestPasswordReset(@RequestParam String email, Model model) {

        String token = userService.generatePasswordResetToken(email);

        if (token == null) {
            model.addAttribute("error", "Email address not found.");
            return "auth/reset-request";
        }

        User user = userService.findByEmail(email);
        emailService.sendPasswordResetEmail(email, user.getUsername(), token);

        model.addAttribute("success", "Password reset email sent successfully.");
        return "auth/reset-request";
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

        if (!userService.validatePasswordResetToken(token)) {
            model.addAttribute("error", "Invalid or expired password reset link.");
            return "auth/password-reset";
        }

        User user = userService.findByResetToken(token);

        model.addAttribute("token", token);
        model.addAttribute("email", user.getEmail());

        return "auth/password-reset";
    }

    @GetMapping("/reset-request")
    public String showResetRequestPage() {
        return "auth/reset-request";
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

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("token", token);
            model.addAttribute("email", email);
            return "auth/password-reset";
        }

        boolean success = userService.resetPasswordWithToken(token, newPassword);

        if (!success) {
            model.addAttribute("error", "Password reset failed. Token may be invalid or expired.");
            return "auth/password-reset";
        }
        model.addAttribute("success", "Password reset successfully! You can now log in.");
        return "auth/password-reset";
    }
}

