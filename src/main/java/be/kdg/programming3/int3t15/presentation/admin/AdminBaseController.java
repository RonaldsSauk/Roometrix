package be.kdg.programming3.int3t15.presentation.admin;

import be.kdg.programming3.int3t15.domain.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Base controller for admin functionality providing common utilities.
 * All admin controllers should extend this class to reuse authentication
 * and safe data fetching methods.
 *
 */
public abstract class AdminBaseController {

    /**
     * Check if the current user is an admin.
     * Adds user to model if authenticated as admin.
     *
     * @param session the HTTP session
     * @param model the Spring model
     * @return true if user is admin, false otherwise
     */
    protected boolean checkAdmin(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return false;
        }
        if (user.getRole() == null || !user.getRole().equalsIgnoreCase("ADMIN")) {
            return false;
        }
        model.addAttribute("user", user);
        return true;
    }

    /**
     * Get the logged-in user from session.
     *
     * @param session the HTTP session
     * @return the User or null if not logged in
     */
    protected User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    /**
     * Safe count helper - returns 0 if table doesn't exist or query fails.
     *
     * @param supplier the supplier that provides the count
     * @return the count or 0 on failure
     */
    protected long safeCount(Supplier<Long> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Safe list helper - returns empty list if table doesn't exist or query fails.
     *
     * @param supplier the supplier that provides the list
     * @param <T> the type of list elements
     * @return the list or empty list on failure
     */
    protected <T> List<T> safeList(Supplier<List<T>> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}

