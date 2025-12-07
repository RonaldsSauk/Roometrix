package be.kdg.programming3.int3t15.repository;
import be.kdg.programming3.int3t15.domain.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {
    Optional<UserSettings> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    void deleteByUserId(Long userId);

    /**
     * Find all user settings where email notifications are enabled
     */
    @Query("SELECT us FROM UserSettings us JOIN FETCH us.user WHERE us.emailNotifications = true")
    List<UserSettings> findAllWithEmailNotificationsEnabled();
}
