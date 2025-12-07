package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.CartItem;
import be.kdg.programming3.int3t15.domain.Plan;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * REST API Controller for cart operations
 */
@RestController
@Slf4j
@RequestMapping("/api/cart")
public class CartApiController {

    /**
     * Update cart item quantity
     */
    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updateCartItem(@RequestBody Map<String, Object> request,
                                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        Long productId = Long.valueOf(request.get("productId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        
        @SuppressWarnings("unchecked")
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        if (quantity <= 0) {
            cart.remove(productId);
            log.info("Removed product {} from cart (quantity <= 0)", productId);
        } else if (cart.containsKey(productId)) {
            cart.get(productId).setQuantity(quantity);
            log.info("Updated product {} quantity to {}", productId, quantity);
        }

        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart, session));

        return ResponseEntity.ok(response);
    }

    /**
     * Remove item from cart
     */
    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(@PathVariable Long productId,
                                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        @SuppressWarnings("unchecked")
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        cart.remove(productId);
        session.setAttribute("cart", cart);

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        response.put("cartTotal", getCartTotal(cart, session));

        log.info("Removed product {} from cart", productId);
        return ResponseEntity.ok(response);
    }

    /**
     * Remove subscription from cart
     */
    @DeleteMapping("/remove-subscription")
    public ResponseEntity<Map<String, Object>> removeSubscription(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        session.removeAttribute("cartSubscription");

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        
        @SuppressWarnings("unchecked")
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();
        response.put("cartTotal", getCartTotal(cart, session));

        log.info("Removed subscription from cart");
        return ResponseEntity.ok(response);
    }

    /**
     * Remove subscription upgrade from cart
     */
    @DeleteMapping("/remove-upgrade")
    public ResponseEntity<Map<String, Object>> removeUpgrade(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        session.removeAttribute("subscriptionUpgrade");

        response.put("success", true);
        response.put("cartItemCount", getCartItemCount(session));
        
        @SuppressWarnings("unchecked")
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();
        response.put("cartTotal", getCartTotal(cart, session));

        log.info("Removed subscription upgrade from cart");
        return ResponseEntity.ok(response);
    }

    /**
     * Clear entire cart
     */
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearCart(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        session.removeAttribute("cart");
        session.removeAttribute("cartSubscription");
        session.removeAttribute("subscriptionUpgrade");

        response.put("success", true);
        response.put("cartItemCount", 0);
        response.put("cartTotal", BigDecimal.ZERO);

        log.info("Cleared entire cart");
        return ResponseEntity.ok(response);
    }

    // Helper methods
    private int getCartItemCount(HttpSession session) {
        @SuppressWarnings("unchecked")
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        SubscriptionController.SubscriptionUpgradeItem upgradeItem = 
            (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");
        
        int count = 0;
        if (cart != null) {
            count = cart.values().stream().mapToInt(CartItem::getQuantity).sum();
        }
        if (cartSubscription != null) count++;
        if (upgradeItem != null) count++;
        
        return count;
    }

    private BigDecimal getCartTotal(Map<Long, CartItem> cart, HttpSession session) {
        BigDecimal total = BigDecimal.ZERO;
        
        if (cart != null) {
            for (CartItem item : cart.values()) {
                total = total.add(item.getTotalPrice());
            }
        }
        
        Plan cartSubscription = (Plan) session.getAttribute("cartSubscription");
        if (cartSubscription != null) {
            total = total.add(cartSubscription.getPrice());
        }
        
        SubscriptionController.SubscriptionUpgradeItem upgradeItem = 
            (SubscriptionController.SubscriptionUpgradeItem) session.getAttribute("subscriptionUpgrade");
        if (upgradeItem != null) {
            total = total.add(upgradeItem.getPrice());
        }
        
        return total;
    }
}

