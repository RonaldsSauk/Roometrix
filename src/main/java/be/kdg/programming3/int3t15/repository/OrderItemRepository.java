package be.kdg.programming3.int3t15.repository;
import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.Enums.OrderItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);
    List<OrderItem> findByItemType(OrderItemType itemType);
    List<OrderItem> findByOrderIdAndItemType(Long orderId, OrderItemType itemType);
    List<OrderItem> findByProductId(Long productId);
    List<OrderItem> findByPlanId(Long planId);
    long countByOrderId(Long orderId);
    void deleteByOrderId(Long orderId);
}
