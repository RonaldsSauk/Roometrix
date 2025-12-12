package be.kdg.programming3.int3t15.presentation.admin;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.UserSettings;
import be.kdg.programming3.int3t15.repository.UserRepository;
import be.kdg.programming3.int3t15.repository.UserSettingsRepository;
import be.kdg.programming3.int3t15.service.EmailService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller for email notification management in admin panel.
 * Handles sending bulk notifications to users with email notifications enabled.
 *
 */
@Controller
@Slf4j
@RequestMapping("/admin")
public class AdminNotificationController extends AdminBaseController {

    private final UserRepository userRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final EmailService emailService;

    public AdminNotificationController(UserRepository userRepository,
                                       UserSettingsRepository userSettingsRepository,
                                       EmailService emailService) {
        this.userRepository = userRepository;
        this.userSettingsRepository = userSettingsRepository;
        this.emailService = emailService;
    }

    /**
     * Email Notifications Page - shows statistics and notification form.
     */
    @GetMapping("/notifications")
    public String showNotificationsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing notifications page");

        // Get total registered users (excluding admins)
        long totalUsers = safeCount(userRepository::countNonAdminUsers);

        // Get count of users with email notifications enabled (excluding admins)
        List<UserSettings> usersWithNotifications = userSettingsRepository.findAllWithEmailNotificationsEnabled();
        long usersWithNotificationsEnabled = usersWithNotifications.stream()
                .filter(us -> us.getUser() != null && !"ADMIN".equalsIgnoreCase(us.getUser().getRole()))
                .count();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("usersWithNotificationsEnabled", usersWithNotificationsEnabled);

        return "admin/admin-notifications";
    }

    /**
     * Preview email - sends to Roometrix for review.
     */
    @PostMapping("/notifications/preview")
    public String previewNotification(@RequestParam String recipientType,
                                      @RequestParam String subject,
                                      @RequestParam String message,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        try {
            String previewSubject = "[PREVIEW] " + subject;
            String previewMessage = "=== EMAIL PREVIEW ===\n" +
                    "Recipients: " + recipientType + "\n" +
                    "Subject: " + subject + "\n" +
                    "========================\n\n" + message;

            emailService.sendEmail("roometrixcompany@gmail.com", previewSubject, previewMessage);

            log.info("Admin sent preview email to Roometrix");
            redirectAttributes.addFlashAttribute("success", "Preview email sent to roometrixcompany@gmail.com");
        } catch (Exception e) {
            log.error("Failed to send preview email: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to send preview: " + e.getMessage());
        }

        return "redirect:/admin/notifications";
    }

    /**
     * Send email notification to users with email notifications enabled.
     */
    @PostMapping("/notifications/send")
    public String sendNotification(@RequestParam String recipientType,
                                   @RequestParam String subject,
                                   @RequestParam String message,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        List<UserSettings> usersWithNotifications = userSettingsRepository.findAllWithEmailNotificationsEnabled();

        int sentCount = 0;
        int skippedCount = 0;

        for (UserSettings userSettings : usersWithNotifications) {
            User recipient = userSettings.getUser();

            // Skip admin users
            if ("ADMIN".equalsIgnoreCase(recipient.getRole())) {
                skippedCount++;
                continue;
            }

            try {
                emailService.sendEmail(recipient.getEmail(), subject, message);
                sentCount++;
                log.debug("Sent notification to: {}", recipient.getEmail());
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", recipient.getEmail(), e.getMessage());
            }
        }

        log.info("Admin sent notification to {} users ({} skipped)", sentCount, skippedCount);
        redirectAttributes.addFlashAttribute("success", "Notification sent to " + sentCount + " users");

        return "redirect:/admin/notifications";
    }
}

