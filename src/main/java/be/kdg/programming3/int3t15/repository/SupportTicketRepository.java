package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.SupportTicket;
import be.kdg.programming3.int3t15.domain.Enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for SupportTicket entity
 */
@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    /**
     * Find all tickets by user ID, ordered by created date descending
     */
    List<SupportTicket> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Find all tickets by status
     */
    List<SupportTicket> findByStatus(TicketStatus status);

    /**
     * Find all tickets ordered by created date descending (for admin)
     */
    List<SupportTicket> findAllByOrderByCreatedAtDesc();

    /**
     * Find all tickets with pagination (for admin)
     */
    Page<SupportTicket> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find tickets by status with pagination
     */
    Page<SupportTicket> findByStatusOrderByCreatedAtDesc(TicketStatus status, Pageable pageable);

    /**
     * Find the most recent tickets by user ID (limited)
     */
    List<SupportTicket> findTop3ByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Count tickets by status
     */
    long countByStatus(TicketStatus status);
}

