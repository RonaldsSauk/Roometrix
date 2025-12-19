package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.OrderShipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderShipmentRepository extends JpaRepository<OrderShipment, Long> {

    /**
     * Find all shipments for a specific order
     */
    List<OrderShipment> findByOrderId(Long orderId);
}

