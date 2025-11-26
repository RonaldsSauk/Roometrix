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
 * Controller for e-commerce pages
 * Handles product browsing, cart, checkout, and orders
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class EcommerceController {

    /**
     * Product details page
     */
    @GetMapping("/product-details")
    public String showProductDetails(@RequestParam(required = false) String productId,
                                     Model model,
                                     HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        model.addAttribute("productId", productId != null ? productId : "RMX-MSP-001");
        log.info("Showing product details for: {}", productId);

        return "shop/product-details";
    }

    /**
     * Shopping cart page
     */
    @GetMapping("/cart")
    public String showCart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing shopping cart");
        return "shop/cart";
    }

    /**
     * Checkout page
     */
    @GetMapping("/checkout")
    public String showCheckout(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        log.info("Showing checkout page");
        return "shop/checkout";
    }

    /**
     * Process checkout and show confirmation
     */
    @PostMapping("/checkout/complete")
    public String completeCheckout(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        // Generate order number
        String orderNumber = "ORD-2025-11-26-" + System.currentTimeMillis();
        model.addAttribute("orderNumber", orderNumber);

        log.info("Order completed: {}", orderNumber);
        return "shop/order-confirmation";
    }

    /**
     * Order confirmation page
     */
    @GetMapping("/order-confirmation")
    public String showOrderConfirmation(@RequestParam(required = false) String orderNumber,
                                       Model model,
                                       HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            model.addAttribute("user", user);
        }

        model.addAttribute("orderNumber", orderNumber != null ? orderNumber : "ORD-2025-11-26-001");
        log.info("Showing order confirmation");

        return "shop/order-confirmation";
    }
}

