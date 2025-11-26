package be.kdg.programming3.int3t15.presentation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for public pages (landing page, login, signup)
 * Handles navigation to authentication and registration pages
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class PageController {

    /**
     * Landing page - public access
     * Shows hero section with features
     */
    @GetMapping("/index")
    public String showLandingPage() {
        log.info("Showing landing page");
        return "public/index";
    }

    /**
     * Login page - public access
     * Shows login form with tabs for login/signup
     */
    @GetMapping("/login")
    public String showLoginPage() {
        log.info("Showing login page");
        return "auth/login-dashboard";
    }

    /**
     * Signup page - public access
     * Shows registration form with tabs for login/signup
     */
    @GetMapping("/signup")
    public String showSignupPage() {
        log.info("Showing signup page");
        return "auth/signup";
    }
}

