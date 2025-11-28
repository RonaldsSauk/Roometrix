package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.EmailService;
import be.kdg.programming3.int3t15.service.LoginAttemptService;
import be.kdg.programming3.int3t15.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller("/register")
@Slf4j
@RequestMapping
public class UserController {

    private final UserService userService;
    private final  EmailService emailService;
    private final LoginAttemptService loginAttemptService;

    public UserController(UserService userService, EmailService emailService, LoginAttemptService loginAttemptService) {
        this.userService = userService;
        this.emailService = emailService;
        this.loginAttemptService = loginAttemptService;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegisterForm(@ModelAttribute("user") User user, Model model, HttpSession session) {

        //check if email exists
        if ((userService.findByEmail(user.getEmail()) != null)) {
            model.addAttribute("emailError", "Email already in use");
            log.info("Email {} already in use", user.getEmail());
            model.addAttribute("user", user);
            return "auth/register";
        }

        //check if username exists
        if (userService.findByUsername(user.getUsername()) != null) {
            model.addAttribute("usernameError", "Username already in use");
            log.info("Username {} already in use", user.getUsername());
            model.addAttribute("user", user);
            return "auth/register";
        }

        log.info("Registering user: {}", user.getUsername());
        userService.saveUser(user);

        try {
            emailService.sendAccountCreationEmail(user.getEmail(), user.getUsername());
        } catch (Exception e) {
            log.error("Could not send registration confirmation email to {}", user.getEmail());
            // do NOT fail registration
        }

        // Automatically log in the user after successful registration
        session.setAttribute("loggedInUser", user);
        log.info("User {} registered and logged in successfully", user.getUsername());

        return "redirect:/pages/realtime-panel";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String processLoginForm(@RequestParam String email,
                                   @RequestParam String password,
                                   Model model,
                                   HttpServletRequest request,
                                   HttpSession session) {

        String ip = request.getRemoteAddr();

        if (loginAttemptService.isBlocked(ip)) {
            long minutes = loginAttemptService.getMinutesLeft(ip);
            model.addAttribute("loginError", "Too many attempts. Try again in " + minutes + " minutes.");
            return "auth/login";
        }

        User user = userService.findByEmail(email);

        if (user == null || !password.equals(user.getPassword())) {
            loginAttemptService.recordFailedAttempt(ip);
            model.addAttribute("loginError", "Invalid email or password");
            return "auth/login";
        }

        // SUCCESS
        loginAttemptService.recordSuccess(ip);
        session.setAttribute("loggedInUser", user);
        return "redirect:/pages/realtime-panel";


        // For development purposes only (not secure)
//        if (password.equals(user.getPassword())) {
//            loginAttemptService.recordSuccess(ip);
//            session.setAttribute("loggedInUser", user);
//            log.info("User {} logged in successfully", user.getUsername());
//            return "redirect:/pages/realtime-panel";
//        }
//
//        model.addAttribute("loginError", "Invalid email or password");
//        return "auth/login";
    }

    @GetMapping("/index")
    public String home(Model model, HttpSession session) {
        User logged = (User) session.getAttribute("loggedInUser");

        if (logged == null){
            return "redirect:/login";
        }

        model.addAttribute("user", logged);
        return "index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        log.info("User logged out successfully");
        return "redirect:/login";
    }
}
