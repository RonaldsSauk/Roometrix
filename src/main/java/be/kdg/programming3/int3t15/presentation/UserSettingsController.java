package be.kdg.programming3.int3t15.presentation;

import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.UserDetails;
import be.kdg.programming3.int3t15.domain.UserSettings;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import be.kdg.programming3.int3t15.service.UserProfileService;
import be.kdg.programming3.int3t15.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


/**
 * Controller for user settings and preferences
 * Handles profile updates, dashboard preferences, and notification settings
 */
@Controller
@Slf4j
@RequestMapping("/pages")
public class UserSettingsController {

    private final UserProfileService userProfileService;
    private final UserService userService;
    private final SubscriptionRepository subscriptionRepository;

    public UserSettingsController(UserProfileService userProfileService,
                                  UserService userService,
                                  SubscriptionRepository subscriptionRepository) {
        this.userProfileService = userProfileService;
        this.userService = userService;
        this.subscriptionRepository = subscriptionRepository;
    }

    /**
     * User settings page
     */
    @GetMapping("/user-settings")
    public String showUserSettings(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        // Load user details and settings from database
        UserDetails userDetails = userProfileService.getOrCreateUserDetails(user);
        UserSettings userSettings = userProfileService.getOrCreateUserSettings(user);

        // Load subscription data for billing information
        Subscription subscription =
            subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId()).orElse(null);

        model.addAttribute("user", user);
        model.addAttribute("userDetails", userDetails);
        model.addAttribute("userSettings", userSettings);
        model.addAttribute("subscription", subscription);

        log.info("Showing user settings page for user: {}", user.getId());
        return "user/user-settings";
    }

    /**
     * Update profile information
     */
    @PostMapping("/user-settings/update-profile")
    public String updateProfile(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam(required = false) String phone,
                               @RequestParam(required = false) String firstName,
                               @RequestParam(required = false) String lastName,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Profile update requested by user: {}", user.getId());

            // Update basic user info if changed
            if (!user.getUsername().equals(username) || !user.getEmail().equals(email)) {
                user.setUsername(username);
                user.setEmail(email);
                userService.updateUser(user);
                session.setAttribute("loggedInUser", user);
            }

            // Update user details (phone, name)
            UserDetails details = userProfileService.getOrCreateUserDetails(user);
            details.setPhone(phone);
            details.setFirstName(firstName);
            details.setLastName(lastName);
            userProfileService.updateUserDetails(user.getId(), firstName, lastName, phone,
                    details.getAddressLine1(), details.getAddressLine2(),
                    details.getCity(), details.getPostalCode(), details.getCountry());

            redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
            log.info("Profile updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating profile for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to update profile");
        }

        return "redirect:/pages/user-settings";
    }

    /**
     * Update dashboard preferences
     */
    @PostMapping("/user-settings/update-preferences")
    public String updatePreferences(@RequestParam String theme,
                                   @RequestParam(required = false) String layout,
                                   @RequestParam(required = false) String defaultDashboard,
                                   @RequestParam(required = false) String language,
                                   @RequestParam(required = false) String timezone,
                                   RedirectAttributes redirectAttributes,
                                   HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Preferences update requested by user: {} - theme={}, language={}",
                    user.getId(), theme, language);

            // Get current settings to preserve other values
            UserSettings settings = userProfileService.getOrCreateUserSettings(user);

            userProfileService.updateUserSettings(
                    user.getId(),
                    language != null ? language : settings.getLanguage(),
                    timezone != null ? timezone : settings.getTimezone(),
                    theme,
                    settings.getEmailNotifications(),
                    settings.getPushNotifications()
            );

            redirectAttributes.addFlashAttribute("success", "Preferences saved successfully");
            log.info("Preferences updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating preferences for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to save preferences");
        }

        return "redirect:/pages/user-settings";
    }

    /**
     * Update notification settings
     */
    @PostMapping("/user-settings/update-notifications")
    public String updateNotifications(@RequestParam(required = false, defaultValue = "false") Boolean emailNotifications,
                                      @RequestParam(required = false, defaultValue = "false") Boolean newsletter,
                                      RedirectAttributes redirectAttributes,
                                      HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Notification settings update requested by user: {}", user.getId());

            // Get current settings to preserve other values
            UserSettings settings = userProfileService.getOrCreateUserSettings(user);

            userProfileService.updateUserSettings(
                    user.getId(),
                    settings.getLanguage(),
                    settings.getTimezone(),
                    settings.getTheme(),
                    emailNotifications,
                    newsletter  // Store newsletter preference in pushNotifications field
            );

            redirectAttributes.addFlashAttribute("success", "Notification settings saved successfully");
            log.info("Notification settings updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating notification settings for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to save notification settings");
        }

        return "redirect:/pages/user-settings";
    }

    /**
     * Delete account (deletes user profile data and invalidates session)
     */
    @PostMapping("/user-settings/delete-account")
    public String deleteAccount(@RequestParam String confirmEmail,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        // Verify email confirmation
        if (!user.getEmail().equalsIgnoreCase(confirmEmail)) {
            redirectAttributes.addFlashAttribute("error", "Email confirmation does not match");
            return "redirect:/pages/user-settings";
        }

        try {
            log.warn("Account deletion requested by user: {} ({})", user.getId(), user.getEmail());

            // Delete all profile data (UserDetails, UserSettings)
            userProfileService.deleteUserProfileData(user.getId());

            // Note: Full user deletion would be handled by UserService
            // For now, we just delete profile data and log out

            log.info("Profile data deleted for user: {}", user.getId());

            // Clear session and redirect to login
            session.invalidate();

            return "redirect:/login?deleted=true";
        } catch (Exception e) {
            log.error("Error deleting account for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete account");
            return "redirect:/pages/user-settings";
        }
    }

    /**
     * Update billing/shipping address
     */
    @PostMapping("/billing/update-address")
    public String updateBillingAddress(@RequestParam(required = false) String fullName,
                                       @RequestParam(required = false) String address1,
                                       @RequestParam(required = false) String address2,
                                       @RequestParam(required = false) String city,
                                       @RequestParam(required = false) String postalCode,
                                       @RequestParam(required = false) String country,
                                       RedirectAttributes redirectAttributes,
                                       HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Billing address update requested by user: {}", user.getId());

            // Parse fullName into firstName and lastName
            String firstName = "";
            String lastName = "";
            if (fullName != null && !fullName.trim().isEmpty()) {
                String[] parts = fullName.trim().split("\\s+", 2);
                firstName = parts[0];
                lastName = parts.length > 1 ? parts[1] : "";
            }

            // Get current phone to preserve it
            UserDetails currentDetails = userProfileService.getOrCreateUserDetails(user);

            userProfileService.updateUserDetails(
                    user.getId(),
                    firstName,
                    lastName,
                    currentDetails.getPhone(),
                    address1,
                    address2,
                    city,
                    postalCode,
                    country
            );

            redirectAttributes.addFlashAttribute("success", "Billing address updated successfully");
            log.info("Billing address updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating billing address for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to update billing address");
        }

        return "redirect:/pages/billing-settings";
    }

    /**
     * Update billing cycle
     */
    @PostMapping("/billing/update-cycle")
    public String updateBillingCycle(@RequestParam String billingCycle,
                                     RedirectAttributes redirectAttributes,
                                     HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Billing cycle update requested by user: {} - cycle: {}", user.getId(), billingCycle);

            // TODO: Implement billing cycle update in database
            // This would typically update a subscription record

            redirectAttributes.addFlashAttribute("success", "Billing cycle updated to " + billingCycle);
            log.info("Billing cycle updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating billing cycle for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to update billing cycle");
        }

        return "redirect:/pages/billing-settings";
    }

    /**
     * Update payment method
     */
    @PostMapping("/billing/update-payment")
    public String updatePaymentMethod(@RequestParam String paymentMethod,
                                      @RequestParam(required = false) String cardNumber,
                                      @RequestParam(required = false) String expiry,
                                      @RequestParam(required = false) String cvv,
                                      @RequestParam(required = false) String cardholderName,
                                      @RequestParam(required = false) String paypalEmail,
                                      @RequestParam(required = false) String iban,
                                      @RequestParam(required = false) String accountHolder,
                                      RedirectAttributes redirectAttributes,
                                      HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Payment method update requested by user: {} - method: {}", user.getId(), paymentMethod);

            // TODO: Implement payment method storage in database
            // This would typically create a payment_methods record with encrypted data

            String methodDisplay = switch (paymentMethod) {
                case "CARD" -> "Credit/Debit Card";
                case "PAYPAL" -> "PayPal";
                case "BANCONTACT" -> "Bancontact";
                default -> paymentMethod;
            };

            redirectAttributes.addFlashAttribute("success", "Payment method updated to " + methodDisplay);
            log.info("Payment method updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating payment method for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to update payment method");
        }

        return "redirect:/pages/billing-settings";
    }

    /**
     * Update billing information (billing cycle and payment method)
     */
    @PostMapping("/user-settings/update-billing")
    public String updateBillingInfo(@RequestParam String billingCycle,
                                     @RequestParam String paymentMethod,
                                     @RequestParam(required = false) String cardNumber,
                                     @RequestParam(required = false) String expiry,
                                     @RequestParam(required = false) String cvv,
                                     @RequestParam(required = false) String cardholderName,
                                     @RequestParam(required = false) String paypalEmail,
                                     @RequestParam(required = false) String iban,
                                     @RequestParam(required = false) String accountHolder,
                                     RedirectAttributes redirectAttributes,
                                     HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("Billing information update requested by user: {} - cycle: {}, method: {}",
                    user.getId(), billingCycle, paymentMethod);

            // TODO: Implement billing information storage in database
            // This would typically update subscription and payment_methods tables

            String methodDisplay = switch (paymentMethod) {
                case "CARD" -> "Credit/Debit Card";
                case "PAYPAL" -> "PayPal";
                case "BANCONTACT" -> "Bancontact";
                default -> paymentMethod;
            };

            redirectAttributes.addFlashAttribute("success",
                    "Billing information updated: " + billingCycle + " cycle with " + methodDisplay);
            log.info("Billing information updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating billing information for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to update billing information");
        }

        return "redirect:/pages/user-settings";
    }

    /**
     * Update all settings (profile, preferences, notifications, billing, shipping) in one request
     */
    @PostMapping("/user-settings/update-all")
    public String updateAllSettings(@RequestParam String username,
                                    @RequestParam String email,
                                    @RequestParam(required = false) String phone,
                                    @RequestParam(required = false) String firstName,
                                    @RequestParam(required = false) String lastName,
                                    @RequestParam String theme,
                                    @RequestParam(required = false, defaultValue = "false") Boolean emailNotifications,
                                    @RequestParam(required = false, defaultValue = "false") Boolean newsletter,
                                    @RequestParam(required = false) String billingCycle,
                                    @RequestParam(required = false) String paymentMethod,
                                    @RequestParam(required = false) String cardNumber,
                                    @RequestParam(required = false) String expiry,
                                    @RequestParam(required = false) String cvv,
                                    @RequestParam(required = false) String cardholderName,
                                    @RequestParam(required = false) String paypalEmail,
                                    @RequestParam(required = false) String iban,
                                    @RequestParam(required = false) String accountHolder,
                                    @RequestParam(required = false) String addressLine1,
                                    @RequestParam(required = false) String addressLine2,
                                    @RequestParam(required = false) String city,
                                    @RequestParam(required = false) String postalCode,
                                    @RequestParam(required = false) String country,
                                    RedirectAttributes redirectAttributes,
                                    HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            log.info("All settings update requested by user: {}", user.getId());

            // 1. Update basic user info
            if (!user.getUsername().equals(username) || !user.getEmail().equals(email)) {
                user.setUsername(username);
                user.setEmail(email);
                userService.updateUser(user);
                session.setAttribute("loggedInUser", user);
            }

            // 2. Update user details (phone, name, address)
            userProfileService.updateUserDetails(user.getId(), firstName, lastName, phone,
                    addressLine1, addressLine2, city, postalCode, country);

            // 3. Update user settings (theme, notifications)
            UserSettings settings = userProfileService.getOrCreateUserSettings(user);
            userProfileService.updateUserSettings(
                    user.getId(),
                    settings.getLanguage(),
                    settings.getTimezone(),
                    theme,
                    emailNotifications,
                    newsletter
            );

            // 4. Update billing information (if provided and user is not ADMIN)
            if (!"ADMIN".equals(user.getRole()) &&
                (billingCycle != null || (paymentMethod != null && !paymentMethod.isEmpty()))) {
                log.info("Billing information included - cycle: {}, method: {}", billingCycle, paymentMethod);

                // Get or create subscription for user
                be.kdg.programming3.int3t15.domain.Subscription subscription =
                    subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId()).orElse(null);

                if (subscription != null) {
                    // Update existing subscription
                    if (billingCycle != null) {
                        subscription.setBillingCycle(billingCycle);
                    }
                    if (paymentMethod != null && !paymentMethod.isEmpty()) {
                        subscription.setPaymentMethod(paymentMethod);
                    }
                    subscription.setUpdatedAt(java.time.LocalDateTime.now());
                    subscriptionRepository.save(subscription);
                    log.info("Updated billing information for subscription: {}", subscription.getId());
                } else {
                    log.warn("No subscription found for user: {}", user.getId());
                }
            }

            redirectAttributes.addFlashAttribute("success", "All settings saved successfully!");
            log.info("All settings updated successfully for user: {}", user.getId());
        } catch (Exception e) {
            log.error("Error updating all settings for user: {}", user.getId(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to save settings");
        }

        return "redirect:/pages/user-settings";
    }
}
