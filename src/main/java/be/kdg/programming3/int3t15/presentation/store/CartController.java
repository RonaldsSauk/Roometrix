package be.kdg.programming3.int3t15.presentation.store;

import be.kdg.programming3.int3t15.domain.CartItem;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.presentation.SubscriptionController;
import be.kdg.programming3.int3t15.repository.ProductRepository;
import be.kdg.programming3.int3t15.service.PlanServiceImpl;
import be.kdg.programming3.int3t15.service.ProductServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Controller for shopping cart operations.
 * Handles adding, updating, and removing items from cart.
 *
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class CartController extends StoreBaseController {

    private final ProductServiceImpl productServiceImpl;
    private final ProductRepository productRepository;
    private final PlanServiceImpl planServiceImpl;

    public CartController(ProductServiceImpl productServiceImpl,
                          ProductRepository productRepository,
                          PlanServiceImpl planServiceImpl) {
        this.productServiceImpl = productServiceImpl;
        this.productRepository = productRepository;
        this.planServiceImpl = planServiceImpl;
    }

    /**
     * View cart page.
     */
    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session) {
        User user = getLoggedInUser(session);
        if (user != null) {
            model.addAttribute("user", user);
        }

        Map<Long, CartItem> cart = getCart(session);
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        SubscriptionController.SubscriptionUpgradeItem upgradeItem =
                (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");

        BigDecimal cartTotal = getCartTotal(cart);
        if (cartSubscription != null) {
            cartTotal = cartTotal.add(cartSubscription.getPrice());
        }
        if (upgradeItem != null) {
            cartTotal = cartTotal.add(upgradeItem.getPrice());
        }

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("cartSubscription", cartSubscription);
        model.addAttribute("subscriptionUpgrade", upgradeItem);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItemCount", getCartItemCount(session));
        model.addAttribute("hasItems", !cart.isEmpty() || cartSubscription != null || upgradeItem != null);

        return "shop/cart";
    }

    /**
     * Add item to cart (AJAX).
     */
    @PostMapping("/cart/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCart(@RequestParam Long productId,
                                                          @RequestParam(defaultValue = "1") Integer quantity,
                                                          HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Product not found");
            return ResponseEntity.badRequest().body(response);
        }

        Product product = productOpt.get();
        Map<Long, CartItem> cart = getCart(session);

        if (cart.containsKey(productId)) {
            CartItem item = cart.get(productId);
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            CartItem item = new CartItem(product, quantity);
            item.setProductIcon(productServiceImpl.getProductIcon(product.getName()));
            cart.put(productId, item);
        }

        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("message", "Added to cart");
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart));

        log.info("Added product {} to cart, quantity: {}", productId, quantity);
        return ResponseEntity.ok(response);
    }

    /**
     * Update cart item quantity (AJAX).
     */
    @PostMapping("/cart/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateCartItem(@RequestParam Long productId,
                                                               @RequestParam Integer quantity,
                                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Map<Long, CartItem> cart = getCart(session);

        if (quantity <= 0) {
            cart.remove(productId);
        } else if (cart.containsKey(productId)) {
            cart.get(productId).setQuantity(quantity);
        }

        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart));

        return ResponseEntity.ok(response);
    }

    /**
     * Remove item from cart (AJAX).
     */
    @PostMapping("/cart/remove")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCart(@RequestParam Long productId,
                                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Map<Long, CartItem> cart = getCart(session);

        cart.remove(productId);
        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart));

        log.info("Removed product {} from cart", productId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get cart count (AJAX).
     */
    @GetMapping("/cart/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartCount(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        response.put("count", getCartItemCount(session));
        return ResponseEntity.ok(response);
    }

    /**
     * Add subscription to cart (AJAX).
     */
    @PostMapping("/cart/add-subscription")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addSubscriptionToCart(@RequestParam Long planId,
                                                                      HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Optional<Plan> planOpt = planServiceImpl.getPlanById(planId);
        if (planOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Subscription plan not found");
            return ResponseEntity.badRequest().body(response);
        }

        Plan plan = planOpt.get();
        session.setAttribute("cartSubscription", plan);

        response.put("success", true);
        response.put("message", "Subscription added to cart");
        response.put("planName", plan.getName());
        response.put("planPrice", plan.getPrice());

        log.info("Added subscription plan {} to cart", plan.getName());
        return ResponseEntity.ok(response);
    }

    /**
     * Remove subscription from cart (AJAX).
     */
    @PostMapping("/cart/remove-subscription")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeSubscriptionFromCart(HttpSession session) {
        session.removeAttribute("cartSubscription");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Subscription removed from cart");
        return ResponseEntity.ok(response);
    }

    /**
     * Remove subscription upgrade from cart (AJAX).
     */
    @DeleteMapping("/cart/remove-upgrade")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeUpgradeFromCart(HttpSession session) {
        session.removeAttribute("subscriptionUpgrade");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Subscription upgrade removed from cart");
        return ResponseEntity.ok(response);
    }
}

