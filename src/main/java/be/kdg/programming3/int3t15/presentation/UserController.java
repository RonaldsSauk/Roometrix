package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

@Controller("/register")
@Slf4j
@RequestMapping
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegisterForm(@ModelAttribute("user") User user, Model model) {

        //check if email exists
        if ((userService.findByEmail(user.getEmail()) != null) &&
                (userService.findByUsername(user.getUsername())) != null) {
            model.addAttribute("emailError", "Email already in use");
            log.info("Email {} already in use", user.getEmail());
            return "auth/register";
        }

        //check if username exists
        if (userService.findByUsername(user.getUsername()) != null) {
            model.addAttribute("usernameError", "Username already in use");
            log.info("Username {} already in use", user.getUsername());
            return "auth/register";
        }
        log.info("Registering user: {}", user.getUsername());
        userService.saveUser(user);
        return "auth/register";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String processLoginForm(@RequestParam String email,
                                   @RequestParam String password,
                                   Model model,
                                   HttpSession session) {

        User user = userService.findByEmail(email);

        if (user == null) {
            model.addAttribute("loginError", "Invalid email or password");
            log.info("Login failed for email: {}", email);
            return "auth/login";
        }

        // Here you would normally check the password using a password encoder

//        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//
//        if (encoder.matches(password, user.getPassword())) {
//            session.setAttribute("loggedInUser", user);
//            log.info("User {} logged in successfully", user.getUsername());
//            return "redirect:/SensorData";
//        }



        // For development purposes only (not secure)
        if (password.equals(user.getPassword())) {
            session.setAttribute("loggedInUser", user);
            log.info("User {} logged in successfully", user.getUsername());
            return "redirect:/";
        }
        return "auth/login";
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
