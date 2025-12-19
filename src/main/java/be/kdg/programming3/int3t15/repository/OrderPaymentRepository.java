package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.OrderPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderPaymentRepository extends JpaRepository<OrderPayment, Long> {

    /**
     * Find all payments for a specific order
     */
    List<OrderPayment> findByOrderId(Long orderId);
}

