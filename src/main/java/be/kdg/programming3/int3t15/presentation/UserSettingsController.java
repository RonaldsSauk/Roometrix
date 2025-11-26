package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for user settings and preferences
 * Handles profile updates, dashboard preferences, and notification settings
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class UserSettingsController {

    /**
     * User settings page
     */
    @GetMapping("/user-settings")
    public String showUserSettings(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing user settings page");
        return "user/user-settings";
    }

    /**
     * Update profile information
     */
    @PostMapping("/user-settings/update-profile")
    public String updateProfile(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam(required = false) String phone,
                               Model model,
                               HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Profile update requested by: {}", email);

        // Update user object (would be done via service in production)
        if (user != null) {
            model.addAttribute("user", user);
        }

        model.addAttribute("success", "Profile updated successfully");
        return "user/user-settings";
    }

    /**
     * Update dashboard preferences
     */
    @PostMapping("/user-settings/update-preferences")
    public String updatePreferences(@RequestParam String theme,
                                   @RequestParam String layout,
                                   @RequestParam String defaultDashboard,
                                   Model model,
                                   HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Preferences updated: theme={}, layout={}, defaultDashboard={}",
                 theme, layout, defaultDashboard);

        if (user != null) {
            model.addAttribute("user", user);
        }

        model.addAttribute("success", "Preferences saved successfully");
        return "user/user-settings";
    }

    /**
     * Update notification settings
     */
    @PostMapping("/user-settings/update-notifications")
    public String updateNotifications(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Notification settings updated");

        if (user != null) {
            model.addAttribute("user", user);
        }

        model.addAttribute("success", "Notification settings saved successfully");
        return "user/user-settings";
    }

    /**
     * Delete account (would require confirmation in production)
     */
    @PostMapping("/user-settings/delete-account")
    public String deleteAccount(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.warn("Account deletion requested by: {}",
                 user != null ? user.getEmail() : "unknown");

        // Clear session and redirect to login
        session.invalidate();

        return "redirect:/pages/login";
    }
}

