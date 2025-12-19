package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.OrderInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderInvoiceRepository extends JpaRepository<OrderInvoice, Long> {

    /**
     * Find all invoices for a specific order
     */
    List<OrderInvoice> findByOrderId(Long orderId);

    /**
     * Find invoice by invoice number
     */
    Optional<OrderInvoice> findByInvoiceNumber(String invoiceNumber);

    /**
     * Check if invoice number exists
     */
    boolean existsByInvoiceNumber(String invoiceNumber);
}

