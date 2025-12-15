package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByOrderNumber(String orderNumber);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status IN :statuses")
    BigDecimal getTotalRevenueByStatuses(@Param("statuses") List<OrderStatus> statuses);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status IN :statuses AND o.createdAt BETWEEN :start AND :end")
    BigDecimal getRevenueByDateRangeAndStatuses(@Param("statuses") List<OrderStatus> statuses, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Convenience methods using default valid statuses
    default BigDecimal getTotalRevenue() {
        return getTotalRevenueByStatuses(List.of(
            OrderStatus.CONFIRMED, OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED));
    }

    default BigDecimal getRevenueByDateRange(LocalDateTime start, LocalDateTime end) {
        return getRevenueByDateRangeAndStatuses(
            List.of(OrderStatus.CONFIRMED, OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED),
            start, end);
    }
}
