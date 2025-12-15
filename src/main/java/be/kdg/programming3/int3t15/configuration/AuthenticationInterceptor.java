package be.kdg.programming3.int3t15.configuration;

import be.kdg.programming3.int3t15.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor that checks if user is authenticated before accessing protected pages.
 * Redirects to login page if user is not logged in.
 */
@Component
@Slf4j
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);

        // Check if user is logged in
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        if (user == null) {
            String requestURI = request.getRequestURI();
            log.warn("Unauthorized access attempt to: {}", requestURI);

            // Check if it's an API request
            String acceptHeader = request.getHeader("Accept");
            boolean isApiRequest = acceptHeader != null && acceptHeader.contains("application/json");

            if (isApiRequest) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"Please log in to access this resource\"}");
                return false;
            }

            // Store the original URL for redirect after login
            session = request.getSession(true);
            session.setAttribute("redirectAfterLogin", requestURI);

            // Redirect to login page
            response.sendRedirect("/login");
            return false;
        }

        return true;
    }
}

