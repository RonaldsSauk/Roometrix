package be.kdg.programming3.int3t15.presentation.admin;

import be.kdg.programming3.int3t15.domain.Enums.TicketStatus;
import be.kdg.programming3.int3t15.domain.Feedback;
import be.kdg.programming3.int3t15.domain.SupportTicket;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.FeedbackRepository;
import be.kdg.programming3.int3t15.repository.SupportTicketRepository;
import be.kdg.programming3.int3t15.service.EmailService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for support ticket and feedback management in admin panel.
 * Handles ticket status updates, responses, and feedback viewing.
 *
 */
@Controller
@Slf4j
@RequestMapping("/admin")
public class AdminSupportController extends AdminBaseController {

    private final SupportTicketRepository supportTicketRepository;
    private final FeedbackRepository feedbackRepository;
    private final EmailService emailService;

    public AdminSupportController(SupportTicketRepository supportTicketRepository,
                                  FeedbackRepository feedbackRepository,
                                  EmailService emailService) {
        this.supportTicketRepository = supportTicketRepository;
        this.feedbackRepository = feedbackRepository;
        this.emailService = emailService;
    }

    /**
     * Support Tickets Page with pagination and filtering.
     */
    @GetMapping("/support-tickets")
    public String showSupportTicketsPage(HttpSession session, Model model,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(required = false) String status) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing support tickets page (page={}, size={}, status={})", page, size, status);

        List<SupportTicket> allTickets = supportTicketRepository.findAllByOrderByCreatedAtDesc();

        // Filter by status if specified
        List<SupportTicket> filteredTickets;
        if (status != null && !status.isEmpty() && !status.equals("all")) {
            try {
                TicketStatus ticketStatus = TicketStatus.valueOf(status.toUpperCase());
                filteredTickets = allTickets.stream()
                        .filter(t -> t.getStatus() == ticketStatus)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                filteredTickets = allTickets;
            }
        } else {
            filteredTickets = allTickets;
        }

        // Manual pagination
        int totalItems = filteredTickets.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        int start = page * size;
        int end = Math.min(start + size, totalItems);

        List<SupportTicket> pagedTickets = start < totalItems
                ? filteredTickets.subList(start, end)
                : new ArrayList<>();

        model.addAttribute("tickets", pagedTickets);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("pageSize", size);
        model.addAttribute("currentStatus", status != null ? status : "all");

        // Get ticket counts by status
        long openCount = supportTicketRepository.countByStatus(TicketStatus.OPEN);
        long inProgressCount = supportTicketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long resolvedCount = supportTicketRepository.countByStatus(TicketStatus.RESOLVED);
        model.addAttribute("openCount", openCount);
        model.addAttribute("inProgressCount", inProgressCount);
        model.addAttribute("resolvedCount", resolvedCount);

        return "admin/admin-support-tickets";
    }

    /**
     * Update ticket status.
     */
    @PostMapping("/support-tickets/{id}/status")
    public String updateTicketStatus(@PathVariable Long id,
                                     @RequestParam String status,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User admin = getLoggedInUser(session);

        try {
            SupportTicket ticket = supportTicketRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

            TicketStatus newStatus = TicketStatus.valueOf(status.toUpperCase());
            ticket.setStatus(newStatus);
            supportTicketRepository.save(ticket);

            log.info("Admin {} updated ticket {} status to {}", admin.getEmail(), id, newStatus);
            redirectAttributes.addFlashAttribute("success", "Ticket #" + id + " status updated to " + newStatus);
        } catch (Exception e) {
            log.error("Error updating ticket status", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update ticket status: " + e.getMessage());
        }

        return "redirect:/admin/support-tickets";
    }

    /**
     * Send email response to ticket user.
     */
    @PostMapping("/support-tickets/{id}/respond")
    public String respondToTicket(@PathVariable Long id,
                                  @RequestParam String responseMessage,
                                  @RequestParam(required = false, defaultValue = "false") boolean markResolved,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User admin = getLoggedInUser(session);

        try {
            SupportTicket ticket = supportTicketRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

            String subject = "Re: " + ticket.getSubject() + " [Ticket #" + id + "]";
            String emailBody = "Dear Customer,\n\n" +
                    "Thank you for contacting Roometrix Support regarding your ticket:\n\n" +
                    "Subject: " + ticket.getSubject() + "\n" +
                    "Your message: " + ticket.getDescription() + "\n\n" +
                    "--- Our Response ---\n\n" +
                    responseMessage + "\n\n" +
                    "---\n\n" +
                    "If you have any further questions, please don't hesitate to contact us.\n\n" +
                    "Best regards,\n" +
                    "Roometrix Support Team";

            emailService.sendEmail(ticket.getUserEmail(), subject, emailBody);

            // Update ticket status
            if (markResolved) {
                ticket.setStatus(TicketStatus.RESOLVED);
            } else if (ticket.getStatus() == TicketStatus.OPEN) {
                ticket.setStatus(TicketStatus.IN_PROGRESS);
            }
            supportTicketRepository.save(ticket);

            log.info("Admin {} responded to ticket {} (resolved: {})", admin.getEmail(), id, markResolved);
            redirectAttributes.addFlashAttribute("success", "Response sent to " + ticket.getUserEmail() +
                    (markResolved ? " and ticket marked as resolved" : ""));
        } catch (Exception e) {
            log.error("Error responding to ticket", e);
            redirectAttributes.addFlashAttribute("error", "Failed to send response: " + e.getMessage());
        }

        return "redirect:/admin/support-tickets";
    }

    /**
     * Get ticket details (AJAX).
     */
    @GetMapping("/support-tickets/{id}")
    @ResponseBody
    public Map<String, Object> getTicketDetails(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        User admin = getLoggedInUser(session);
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            response.put("error", "Unauthorized");
            return response;
        }

        try {
            SupportTicket ticket = supportTicketRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

            response.put("id", ticket.getId());
            response.put("subject", ticket.getSubject());
            response.put("description", ticket.getDescription());
            response.put("status", ticket.getStatus().name());
            response.put("userEmail", ticket.getUserEmail());
            response.put("createdAt", ticket.getCreatedAt().toString());
            response.put("updatedAt", ticket.getUpdatedAt() != null ? ticket.getUpdatedAt().toString() : null);
        } catch (Exception e) {
            response.put("error", e.getMessage());
        }

        return response;
    }

    /**
     * Feedback Page with pagination and statistics.
     */
    @GetMapping("/feedback")
    public String showFeedbackPage(HttpSession session, Model model,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        log.info("Admin accessing feedback page (page={}, size={})", page, size);

        List<Feedback> allFeedbacks = feedbackRepository.findAllWithUser();

        // Calculate statistics
        int totalFeedback = allFeedbacks.size();
        double avgRating = allFeedbacks.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);

        // Count this month's feedback
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        long thisMonthCount = allFeedbacks.stream()
                .filter(f -> f.getCreatedAt().isAfter(startOfMonth))
                .count();

        // Calculate positive percentage (rating >= 4)
        long positiveCount = allFeedbacks.stream()
                .filter(f -> f.getRating() >= 4)
                .count();
        int positivePercentage = totalFeedback > 0 ? (int) ((positiveCount * 100) / totalFeedback) : 0;

        // Manual pagination
        int totalPages = (int) Math.ceil((double) totalFeedback / size);
        int start = page * size;
        int end = Math.min(start + size, totalFeedback);

        List<Feedback> pagedFeedbacks = start < totalFeedback
                ? allFeedbacks.subList(start, end)
                : new ArrayList<>();

        model.addAttribute("feedbacks", pagedFeedbacks);
        model.addAttribute("totalFeedback", totalFeedback);
        model.addAttribute("avgRating", String.format("%.1f", avgRating));
        model.addAttribute("thisMonthCount", thisMonthCount);
        model.addAttribute("positivePercentage", positivePercentage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);

        return "admin/admin-feedback";
    }
}

