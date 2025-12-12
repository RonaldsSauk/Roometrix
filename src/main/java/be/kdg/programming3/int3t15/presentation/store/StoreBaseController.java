package be.kdg.programming3.int3t15.presentation.store;

import be.kdg.programming3.int3t15.domain.CartItem;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.User;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Base controller for store functionality providing common utilities.
 * All store controllers should extend this class to reuse cart management methods.
 *
 */
public abstract class StoreBaseController {

    /**
     * Get or create cart from session.
     */
    @SuppressWarnings("unchecked")
    protected Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    /**
     * Get total item count in cart.
     */
    protected int getCartItemCount(HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        int count = cart.values().stream().mapToInt(CartItem::getQuantity).sum();
        if (session.getAttribute("cartSubscription") != null) {
            count += 1;
        }
        if (session.getAttribute("subscriptionUpgrade") != null) {
            count += 1;
        }
        return count;
    }

    /**
     * Calculate cart total price.
     */
    protected BigDecimal getCartTotal(Map<Long, CartItem> cart) {
        return cart.values().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get logged-in user from session.
     */
    protected User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    /**
     * Check if string is blank.
     */
    protected boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}

