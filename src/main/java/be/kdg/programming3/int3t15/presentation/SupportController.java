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
import org.springframework.web.multipart.MultipartFile;

/**
 * Controller for customer support pages
 * Handles contact forms, support tickets, and FAQ
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class SupportController {

    /**
     * Support ticket submission page (for logged-in users)
     */
    @GetMapping("/dashboard-support")
    public String showSupportPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }
        log.info("Showing dashboard support ticket page");
        return "user/dashboard-support";
    }

    /**
     * Handle support ticket submission with file attachment
     */
    @PostMapping("/support/submit")
    public String submitSupportTicket(@RequestParam String category,
                                     @RequestParam String subject,
                                     @RequestParam String description,
                                     @RequestParam(required = false) MultipartFile attachment,
                                     Model model,
                                     HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        // Generate ticket ID
        String ticketId = "TKT-" + System.currentTimeMillis();

        log.info("Support ticket submitted: {} by user: {}", ticketId,
                 user != null ? user.getEmail() : "unknown");

        model.addAttribute("user", user);
        model.addAttribute("success", true);
        model.addAttribute("ticketId", ticketId);

        return "user/dashboard-support";
    }

    /**
     * Feedback submission page
     */
    @GetMapping("/feedback")
    public String showFeedbackPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }
        log.info("Showing feedback page");
        return "user/feedback";
    }

    /**
     * Handle feedback submission
     */
    @PostMapping("/feedback")
    public String submitFeedback(@RequestParam int rating,
                                 @RequestParam String category,
                                 @RequestParam String review,
                                 @RequestParam(required = false) boolean allowContact,
                                 Model model,
                                 HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        log.info("Feedback submitted with rating: {} category: {} by user: {}",
                 rating, category, user != null ? user.getEmail() : "unknown");

        model.addAttribute("user", user);
        model.addAttribute("success", true);

        return "user/feedback";
    }
}

