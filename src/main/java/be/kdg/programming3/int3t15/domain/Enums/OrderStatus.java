package be.kdg.programming3.int3t15.domain.Enums;

/**
 * Enum representing the status of an order in the system.
 */
public enum OrderStatus {
    /** Order has been created but not yet confirmed */
    PENDING,
    /** Order has been confirmed and payment received */
    CONFIRMED,
    /** Order is being processed */
    PROCESSING,
    /** Order has been shipped */
    SHIPPED,
    /** Order has been delivered */
    DELIVERED,
    /** Order has been cancelled */
    CANCELLED,
    /** Order has been refunded */
    REFUNDED
}

