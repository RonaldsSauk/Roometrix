package be.kdg.programming3.int3t15.service;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.UserDetails;
import be.kdg.programming3.int3t15.domain.UserSettings;
import be.kdg.programming3.int3t15.repository.UserDetailsRepository;
import be.kdg.programming3.int3t15.repository.UserRepository;
import be.kdg.programming3.int3t15.repository.UserSettingsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
@Service
@Slf4j
@Transactional
public class UserProfileServiceImpl implements UserProfileService {
    private final UserDetailsRepository userDetailsRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final UserRepository userRepository;
    public UserProfileServiceImpl(UserDetailsRepository userDetailsRepository,
                                  UserSettingsRepository userSettingsRepository,
                                  UserRepository userRepository) {
        this.userDetailsRepository = userDetailsRepository;
        this.userSettingsRepository = userSettingsRepository;
        this.userRepository = userRepository;
    }
    @Override
    public UserDetails getOrCreateUserDetails(User user) {
        return userDetailsRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    log.info("Creating new UserDetails for user: {}", user.getId());
                    // Fetch managed user entity from database to avoid detached entity issues
                    User managedUser = userRepository.findById(user.getId())
                            .orElseThrow(() -> new IllegalArgumentException("User not found: " + user.getId()));
                    UserDetails details = new UserDetails(managedUser);
                    return userDetailsRepository.save(details);
                });
    }
    @Override
    public UserSettings getOrCreateUserSettings(User user) {
        return userSettingsRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    log.info("Creating new UserSettings for user: {}", user.getId());
                    // Fetch managed user entity from database to avoid detached entity issues
                    User managedUser = userRepository.findById(user.getId())
                            .orElseThrow(() -> new IllegalArgumentException("User not found: " + user.getId()));
                    UserSettings settings = new UserSettings(managedUser);
                    return userSettingsRepository.save(settings);
                });
    }
    @Override
    public UserDetails updateUserDetails(Long userId, String firstName, String lastName, String phone,
                                          String addressLine1, String addressLine2,
                                          String city, String postalCode, String country) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        UserDetails details = getOrCreateUserDetails(user);
        details.setFirstName(firstName);
        details.setLastName(lastName);
        details.setPhone(phone);
        details.setAddressLine1(addressLine1);
        details.setAddressLine2(addressLine2);
        details.setCity(city);
        details.setPostalCode(postalCode);
        details.setCountry(country);
        UserDetails saved = userDetailsRepository.save(details);
        log.info("Updated user details for user: {}", userId);
        return saved;
    }
    @Override
    public UserSettings updateUserSettings(Long userId, String language, String timezone, String theme,
                                            Boolean emailNotifications, Boolean pushNotifications) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        UserSettings settings = getOrCreateUserSettings(user);
        if (language != null) {
            settings.setLanguage(language);
        }
        if (timezone != null) {
            settings.setTimezone(timezone);
        }
        if (theme != null) {
            settings.setTheme(theme);
        }
        if (emailNotifications != null) {
            settings.setEmailNotifications(emailNotifications);
        }
        if (pushNotifications != null) {
            settings.setPushNotifications(pushNotifications);
        }
        UserSettings saved = userSettingsRepository.save(settings);
        log.info("Updated user settings for user: {}", userId);
        return saved;
    }
    @Override
    @Transactional(readOnly = true)
    public Optional<UserDetails> getUserDetails(Long userId) {
        return userDetailsRepository.findByUserId(userId);
    }
    @Override
    @Transactional(readOnly = true)
    public Optional<UserSettings> getUserSettings(Long userId) {
        return userSettingsRepository.findByUserId(userId);
    }
    @Override
    public void deleteUserProfileData(Long userId) {
        log.info("Deleting all profile data for user: {}", userId);
        if (userDetailsRepository.existsByUserId(userId)) {
            userDetailsRepository.deleteByUserId(userId);
            log.info("Deleted user details for user: {}", userId);
        }
        if (userSettingsRepository.existsByUserId(userId)) {
            userSettingsRepository.deleteByUserId(userId);
            log.info("Deleted user settings for user: {}", userId);
        }
    }
}
