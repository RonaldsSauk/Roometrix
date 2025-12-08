package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for e-commerce pages
 * Handles product browsing
 * Note: Cart, checkout, and order functionality is handled by StoreController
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
}

