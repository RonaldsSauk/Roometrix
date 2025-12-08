package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.ContactMessage;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.service.ContactService;
import be.kdg.programming3.int3t15.service.PlanServiceImpl;
import be.kdg.programming3.int3t15.service.ProductServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller for global public pages (not in dashboard)
 * Handles homepage, contact, FAQ, legal pages, etc.
 */
@Controller
@Slf4j
public class GlobalController {

    private final ProductServiceImpl productServiceImpl;
    private final PlanServiceImpl planServiceImpl;
    private final ContactService contactService;

    public GlobalController(ProductServiceImpl productServiceImpl, PlanServiceImpl planServiceImpl, ContactService contactService) {
        this.productServiceImpl = productServiceImpl;
        this.planServiceImpl = planServiceImpl;
        this.contactService = contactService;
    }

    /**
     * Homepage (root path)
     */
    @GetMapping("/")
    public String showHomepage() {
        log.info("Showing homepage");
        return "public/index";
    }

    /**
     * Contact page (global, public)
     */
    @GetMapping("/contact")
    public String showContactPage() {
        log.info("Showing global contact page");
        return "public/contact";
    }

    /**
     * Handle contact form submission (global)
     * Sends email to admin and confirmation to customer
     */
    @PostMapping("/contact")
    public String handleContactForm(@RequestParam String fullName,
                                   @RequestParam String email,
                                   @RequestParam String subject,
                                   @RequestParam String message,
                                   RedirectAttributes redirectAttributes) {
        log.info("Global contact form submitted by: {} ({})", fullName, email);

        try {
            ContactMessage contactMessage = new ContactMessage(fullName, email, subject, message);
            contactService.processContactForm(contactMessage);

            redirectAttributes.addFlashAttribute("success", true);
            log.info("Contact form processed successfully for: {}", email);
        } catch (Exception e) {
            log.error("Failed to process contact form for: {}", email, e);
            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to send your message. Please try again later.");
        }

        return "redirect:/contact";
    }

    /**
     * FAQ page (global, public)
     */
    @GetMapping("/faq")
    public String showFaqPage() {
        log.info("Showing global FAQ page");
        return "public/faq";
    }

    /**
     * Redirect /support/tickets to /pages/support/tickets
     */
    @GetMapping("/support/tickets")
    public String redirectSupportTickets() {
        return "redirect:/pages/support/tickets";
    }

    /**
     * Privacy Policy page
     */
    @GetMapping("/privacy")
    public String showPrivacyPage() {
        log.info("Showing privacy policy page");
        return "legal/privacy";
    }

    /**
     * Terms of Service page
     */
    @GetMapping("/terms")
    public String showTermsPage() {
        log.info("Showing terms of service page");
        return "legal/terms";
    }

    /**
     * About Us page
     */
    @GetMapping("/about")
    public String showAboutPage() {
        log.info("Showing about page");
        return "public/about";
    }

    /**
     * Store page (global, public)
     */
    @GetMapping("/store")
    public String showStorePage(Model model) {
        // Load active products from database
        List<Product> products = productServiceImpl.getAllActiveProducts();
        model.addAttribute("products", products);
        model.addAttribute("productService", productServiceImpl); // For icon helper method

        log.info("Showing global store page with {} products", products.size());
        return "public/store";
    }

    /**
     * Pricing page (global, public)
     */
    @GetMapping("/pricing")
    public String showPricingPage(Model model) {
        // Load active subscription plans from database
        List<Plan> plans = planServiceImpl.getAllActivePlans();
        model.addAttribute("plans", plans);
        model.addAttribute("planService", planServiceImpl); // For icon helper method

        log.info("Showing pricing page with {} plans", plans.size());
        return "public/pricing";
    }

    /**
     * Product Demo page
     */
    @GetMapping("/demo")
    public String showDemoPage() {
        log.info("Showing demo page");
        return "public/demo";
    }

    /**
     * Testimonials page
     */
    @GetMapping("/testimonials")
    public String showTestimonialsPage() {
        log.info("Showing testimonials page");
        return "testimonials";
    }

    /**
     * Cookie Policy page
     */
    @GetMapping("/cookies")
    public String showCookiesPage() {
        log.info("Showing cookie policy page");
        return "legal/cookies";
    }

    /**
     * Refund & Cancellation Policy page
     */
    @GetMapping("/refund")
    public String showRefundPage() {
        log.info("Showing refund policy page");
        return "legal/refund";
    }

    /**
     * Warranty Policy page
     */
    @GetMapping("/warranty")
    public String showWarrantyPage() {
        log.info("Showing warranty policy page");
        return "legal/warranty";
    }
}
