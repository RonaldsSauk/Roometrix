package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Feedback;
import be.kdg.programming3.int3t15.domain.Enums.FeedbackCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Feedback entity
 */
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    /**
     * Find all feedback with user eagerly loaded
     */
    @Query("SELECT f FROM Feedback f JOIN FETCH f.user ORDER BY f.createdAt DESC")
    List<Feedback> findAllWithUser();

    /**
     * Find all feedback with user eagerly loaded and pagination
     */
    @Query(value = "SELECT f FROM Feedback f JOIN FETCH f.user ORDER BY f.createdAt DESC",
           countQuery = "SELECT COUNT(f) FROM Feedback f")
    Page<Feedback> findAllWithUserPaged(Pageable pageable);

    /**
     * Find all feedback by user ID
     */
    List<Feedback> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Find feedback by user ID and category
     */
    Feedback findByUserIdAndCategory(Long userId, FeedbackCategory category);

    /**
     * Find all feedback by category
     */
    List<Feedback> findByCategory(FeedbackCategory category);

    /**
     * Check if user already submitted feedback for a category
     */
    boolean existsByUserIdAndCategory(Long userId, FeedbackCategory category);
}

