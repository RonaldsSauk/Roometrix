package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.SupportTicket;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.SupportTicketRepository;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Controller for customer support pages
 * Handles contact forms, support tickets, and FAQ
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class SupportController {

    private final SupportTicketRepository supportTicketRepository;

    public SupportController(SupportTicketRepository supportTicketRepository) {
        this.supportTicketRepository = supportTicketRepository;
    }

    /**
     * Support ticket submission page (for logged-in users)
     */
    @GetMapping("/dashboard-support")
    public String showSupportPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
            // Get recent tickets for this user
            List<SupportTicket> recentTickets = supportTicketRepository.findTop3ByUserIdOrderByCreatedAtDesc(user.getId());
            model.addAttribute("recentTickets", recentTickets);
        }
        log.info("Showing dashboard support ticket page");
        return "user/dashboard-support";
    }

    /**
     * Handle support ticket submission
     */
    @PostMapping("/support/submit")
    public String submitSupportTicket(@RequestParam String subject,
                                     @RequestParam String description,
                                     Model model,
                                     HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            log.warn("Attempted to submit ticket without being logged in");
            return "redirect:/login";
        }

        // Create and save the support ticket
        SupportTicket ticket = new SupportTicket(user, subject, description);
        SupportTicket savedTicket = supportTicketRepository.save(ticket);

        log.info("Support ticket submitted: #{} by user: {}", savedTicket.getId(), user.getEmail());

        model.addAttribute("user", user);
        model.addAttribute("success", true);
        model.addAttribute("ticketId", savedTicket.getId());

        // Refresh recent tickets
        List<SupportTicket> recentTickets = supportTicketRepository.findTop3ByUserIdOrderByCreatedAtDesc(user.getId());
        model.addAttribute("recentTickets", recentTickets);

        return "user/dashboard-support";
    }

    /**
     * View all tickets for the logged-in user
     */
    @GetMapping({"/support/tickets", "/tickets"})
    public String viewAllTickets(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        List<SupportTicket> tickets = supportTicketRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        model.addAttribute("tickets", tickets);
        log.info("User {} viewing all their tickets", user.getEmail());
        return "user/support-tickets";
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

