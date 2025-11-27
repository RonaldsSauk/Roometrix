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
     * Note: Login and registration are now handled by UserController
     * GET & POST /login -> UserController
     * GET & POST /register -> UserController
     */
}

