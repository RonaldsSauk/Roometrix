package be.kdg.programming3.int3t15.service;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.UserDetails;
import be.kdg.programming3.int3t15.domain.UserSettings;
import java.util.Optional;
public interface UserProfileService {
    UserDetails getOrCreateUserDetails(User user);
    UserSettings getOrCreateUserSettings(User user);
    UserDetails updateUserDetails(Long userId, String firstName, String lastName, String phone,
                                   String addressLine1, String addressLine2,
                                   String city, String postalCode, String country);
    UserSettings updateUserSettings(Long userId, String language, String timezone, String theme,
                                     Boolean emailNotifications, Boolean pushNotifications);
    Optional<UserDetails> getUserDetails(Long userId);
    Optional<UserSettings> getUserSettings(Long userId);
    void deleteUserProfileData(Long userId);
}
