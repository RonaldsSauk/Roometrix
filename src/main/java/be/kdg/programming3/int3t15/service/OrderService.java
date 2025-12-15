package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing orders.
 */
public interface OrderService {

    /**
     * Create a new order for a user
     * @param user the user placing the order
     * @return the created order
     */
    Order createOrder(User user);

    /**
     * Get an order by ID
     */
    Optional<Order> getOrderById(Long orderId);

    /**
     * Get an order by order number
     */
    Optional<Order> getOrderByOrderNumber(String orderNumber);

    /**
     * Get an order with items eagerly loaded
     */
    Optional<Order> getOrderWithItems(Long orderId);

    /**
     * Get all orders for a user
     */
    List<Order> getOrdersByUser(User user);

    /**
     * Get all orders for a user with items eagerly loaded
     */
    List<Order> getOrdersByUserWithItems(Long userId);

    /**
     * Get orders by status
     */
    List<Order> getOrdersByStatus(OrderStatus status);

    /**
     * Get orders for user filtered by status
     */
    List<Order> getOrdersByUserAndStatus(User user, OrderStatus status);

    /**
     * Get orders within date range
     */
    List<Order> getOrdersByDateRange(LocalDateTime start, LocalDateTime end);

    /**
     * Add a product item to an order
     */
    OrderItem addProductToOrder(Order order, Product product, int quantity);

    /**
     * Add a subscription plan to an order
     */
    OrderItem addPlanToOrder(Order order, Plan plan, String billingCycle);

    /**
     * Remove an item from an order
     */
    void removeItemFromOrder(Order order, Long itemId);

    /**
     * Update order status
     */
    Order updateOrderStatus(Long orderId, OrderStatus newStatus);

    /**
     * Update billing information
     */
    Order updateBillingInfo(Long orderId, String name, String email, String address,
                           String city, String postalCode, String country);

    /**
     * Update shipping information
     */
    Order updateShippingInfo(Long orderId, String name, String address,
                            String city, String postalCode, String country);

    /**
     * Process payment for an order
     */
    Order processPayment(Long orderId, String paymentMethod, String paymentReference);

    /**
     * Generate invoice for an order
     */
    Order generateInvoice(Long orderId);

    /**
     * Cancel an order
     */
    Order cancelOrder(Long orderId);

    /**
     * Refund an order
     */
    Order refundOrder(Long orderId);

    /**
     * Mark order as shipped
     */
    Order markAsShipped(Long orderId);

    /**
     * Mark order as delivered
     */
    Order markAsDelivered(Long orderId);

    /**
     * Get total revenue
     */
    BigDecimal getTotalRevenue();

    /**
     * Get total revenue for a user
     */
    BigDecimal getTotalRevenueByUser(User user);

    /**
     * Count orders by status
     */
    long countByStatus(OrderStatus status);

    /**
     * Count orders by user
     */
    long countByUser(User user);

    /**
     * Get recent orders
     */
    List<Order> getRecentOrders();

    /**
     * Get orders pending processing
     */
    List<Order> getOrdersPendingProcessing();

    /**
     * Generate unique order number
     */
    String generateOrderNumber();

    /**
     * Generate invoice number
     */
    String generateInvoiceNumber();

    /**
     * Save order
     */
    Order saveOrder(Order order);

    /**
     * Delete order (admin only)
     */
    void deleteOrder(Long orderId);
}
