package be.kdg.programming3.int3t15.repository;
import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;
import be.kdg.programming3.int3t15.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Order> findByOrderNumber(String orderNumber);
    Optional<Order> findByInvoiceNumber(String invoiceNumber);
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);
    List<Order> findByUserAndStatusOrderByCreatedAtDesc(User user, OrderStatus status);
    List<Order> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
    List<Order> findByUserAndCreatedAtBetweenOrderByCreatedAtDesc(User user, LocalDateTime start, LocalDateTime end);
    boolean existsByOrderNumber(String orderNumber);
    boolean existsByInvoiceNumber(String invoiceNumber);
    long countByStatus(OrderStatus status);
    long countByUser(User user);
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status IN ('CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED')")
    java.math.BigDecimal getTotalRevenue();
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.user = :user AND o.status IN ('CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED')")
    java.math.BigDecimal getTotalRevenueByUser(@Param("user") User user);
    List<Order> findTop10ByOrderByCreatedAtDesc();
    @Query("SELECT o FROM Order o WHERE o.status = 'CONFIRMED' ORDER BY o.createdAt ASC")
    List<Order> findOrdersPendingProcessing();
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :orderId")
    Optional<Order> findByIdWithItems(@Param("orderId") Long orderId);
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.user.id = :userId ORDER BY o.createdAt DESC")
    List<Order> findByUserIdWithItems(@Param("userId") Long userId);
}
