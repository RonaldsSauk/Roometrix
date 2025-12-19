package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.OrderAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderAddressRepository extends JpaRepository<OrderAddress, Long> {

    /**
     * Find all addresses for a specific order
     */
    List<OrderAddress> findByOrderId(Long orderId);

    /**
     * Find billing address for a specific order
     */
    Optional<OrderAddress> findByOrderIdAndType(Long orderId, String type);
}

