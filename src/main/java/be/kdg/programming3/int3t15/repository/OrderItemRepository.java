package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;
import be.kdg.programming3.int3t15.domain.Enums.OrderItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderStatus> VALID_STATUSES = List.of(
        OrderStatus.CONFIRMED, OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED);

    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.product.id = :productId AND oi.order.status IN :statuses")
    BigDecimal getRevenueByProductIdAndStatuses(@Param("productId") Long productId, @Param("statuses") List<OrderStatus> statuses);

    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.plan.id = :planId AND oi.order.status IN :statuses")
    BigDecimal getRevenueByPlanIdAndStatuses(@Param("planId") Long planId, @Param("statuses") List<OrderStatus> statuses);

    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.product.id = :productId AND oi.order.status IN :statuses")
    long countQuantitySoldByProductIdAndStatuses(@Param("productId") Long productId, @Param("statuses") List<OrderStatus> statuses);

    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.plan.id = :planId AND oi.order.status IN :statuses")
    long countSubscriptionsByPlanIdAndStatuses(@Param("planId") Long planId, @Param("statuses") List<OrderStatus> statuses);

    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.itemType = :itemType AND oi.order.status IN :statuses")
    BigDecimal getTotalRevenueByItemTypeAndStatuses(@Param("itemType") OrderItemType itemType, @Param("statuses") List<OrderStatus> statuses);

    // Convenience methods
    default BigDecimal getRevenueByProductId(Long productId) {
        return getRevenueByProductIdAndStatuses(productId, VALID_STATUSES);
    }

    default BigDecimal getRevenueByPlanId(Long planId) {
        return getRevenueByPlanIdAndStatuses(planId, VALID_STATUSES);
    }

    default long countQuantitySoldByProductId(Long productId) {
        return countQuantitySoldByProductIdAndStatuses(productId, VALID_STATUSES);
    }

    default long countSubscriptionsByPlanId(Long planId) {
        return countSubscriptionsByPlanIdAndStatuses(planId, VALID_STATUSES);
    }

    default BigDecimal getTotalProductRevenue() {
        return getTotalRevenueByItemTypeAndStatuses(OrderItemType.PRODUCT, VALID_STATUSES);
    }

    default BigDecimal getTotalSubscriptionRevenue() {
        return getTotalRevenueByItemTypeAndStatuses(OrderItemType.SUBSCRIPTION, VALID_STATUSES);
    }
}

