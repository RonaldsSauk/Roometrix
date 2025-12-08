package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findByEmail(String email);
    User findByResetToken(String resetToken);

    // Analytics queries
    @Query("SELECT COUNT(u) FROM User u WHERE u.role != 'ADMIN'")
    long countNonAdminUsers();

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :startDate AND u.role != 'ADMIN'")
    long countUsersCreatedAfter(@Param("startDate") LocalDateTime startDate);

    @Query(value = "SELECT EXTRACT(MONTH FROM created_at) as month, COUNT(*) FROM rm.users " +
           "WHERE created_at >= :startDate AND role != 'ADMIN' " +
           "GROUP BY EXTRACT(MONTH FROM created_at) ORDER BY month", nativeQuery = true)
    List<Object[]> countUsersPerMonth(@Param("startDate") LocalDateTime startDate);
}
