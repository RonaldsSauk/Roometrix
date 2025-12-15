package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;
import be.kdg.programming3.int3t15.exception.ResourceNotFoundException;
import be.kdg.programming3.int3t15.repository.OrderItemRepository;
import be.kdg.programming3.int3t15.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of OrderService for managing orders.
 */
@Service
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    public Order createOrder(User user) {
        log.info("Creating new order for user: {}", user.getId());

        Order order = new Order(user, generateOrderNumber());
        order.setBillingName(user.getUsername());
        order.setBillingEmail(user.getEmail());

        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> getOrderWithItems(Long orderId) {
        return orderRepository.findByIdWithItems(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserWithItems(Long userId) {
        return orderRepository.findByUserIdWithItems(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserAndStatus(User user, OrderStatus status) {
        return orderRepository.findByUserAndStatusOrderByCreatedAtDesc(user, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByDateRange(LocalDateTime start, LocalDateTime end) {
        return orderRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
    }

    @Override
    public OrderItem addProductToOrder(Order order, Product product, int quantity) {
        log.info("Adding product {} to order {}", product.getId(), order.getId());

        OrderItem item = new OrderItem(order, product, quantity);
        order.addItem(item);
        orderRepository.save(order);

        return item;
    }

    @Override
    public OrderItem addPlanToOrder(Order order, Plan plan, String billingCycle) {
        log.info("Adding plan {} to order {}", plan.getId(), order.getId());

        OrderItem item = new OrderItem(order, plan, billingCycle);
        order.addItem(item);
        orderRepository.save(order);

        return item;
    }

    @Override
    public void removeItemFromOrder(Order order, Long itemId) {
        log.info("Removing item {} from order {}", itemId, order.getId());

        OrderItem itemToRemove = order.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem", itemId.toString()));

        order.removeItem(itemToRemove);
        orderRepository.save(order);
    }

    @Override
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating order {} status to {}", orderId, newStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));

        order.setStatus(newStatus);

        // Set timestamps based on status
        switch (newStatus) {
            case SHIPPED -> order.setShippedAt(LocalDateTime.now());
            case DELIVERED -> order.setDeliveredAt(LocalDateTime.now());
            default -> {}
        }

        return orderRepository.save(order);
    }

    @Override
    public Order updateBillingInfo(Long orderId, String name, String email, String address,
                                   String city, String postalCode, String country) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));

        order.setBillingName(name);
        order.setBillingEmail(email);
        order.setBillingAddress(address);
        order.setBillingCity(city);
        order.setBillingPostalCode(postalCode);
        order.setBillingCountry(country);

        return orderRepository.save(order);
    }

    @Override
    public Order updateShippingInfo(Long orderId, String name, String address,
                                    String city, String postalCode, String country) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));

        order.setShippingName(name);
        order.setShippingAddress(address);
        order.setShippingCity(city);
        order.setShippingPostalCode(postalCode);
        order.setShippingCountry(country);

        return orderRepository.save(order);
    }

    @Override
    public Order processPayment(Long orderId, String paymentMethod, String paymentReference) {
        log.info("Processing payment for order {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));

        order.setPaymentMethod(paymentMethod);
        order.setPaymentReference(paymentReference);
        order.setPaymentDate(LocalDateTime.now());
        order.setStatus(OrderStatus.CONFIRMED);

        return orderRepository.save(order);
    }

    @Override
    public Order generateInvoice(Long orderId) {
        log.info("Generating invoice for order {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));

        if (order.getInvoiceNumber() == null) {
            order.setInvoiceNumber(generateInvoiceNumber());
            order.setInvoiceDate(LocalDateTime.now());
        }

        return orderRepository.save(order);
    }

    @Override
    public Order cancelOrder(Long orderId) {
        log.info("Cancelling order {}", orderId);
        return updateOrderStatus(orderId, OrderStatus.CANCELLED);
    }

    @Override
    public Order refundOrder(Long orderId) {
        log.info("Refunding order {}", orderId);
        return updateOrderStatus(orderId, OrderStatus.REFUNDED);
    }

    @Override
    public Order markAsShipped(Long orderId) {
        log.info("Marking order {} as shipped", orderId);
        return updateOrderStatus(orderId, OrderStatus.SHIPPED);
    }

    @Override
    public Order markAsDelivered(Long orderId) {
        log.info("Marking order {} as delivered", orderId);
        return updateOrderStatus(orderId, OrderStatus.DELIVERED);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue() {
        return orderRepository.getTotalRevenue();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenueByUser(User user) {
        return orderRepository.getTotalRevenueByUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByUser(User user) {
        return orderRepository.countByUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getRecentOrders() {
        return orderRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersPendingProcessing() {
        return orderRepository.findOrdersPendingProcessing();
    }

    @Override
    public String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String orderNumber = "RM-" + timestamp + "-" + random;

        // Ensure uniqueness
        while (orderRepository.existsByOrderNumber(orderNumber)) {
            random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            orderNumber = "RM-" + timestamp + "-" + random;
        }

        return orderNumber;
    }

    @Override
    public String generateInvoiceNumber() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String invoiceNumber = "INV-" + year + "-" + random;

        // Ensure uniqueness
        while (orderRepository.existsByInvoiceNumber(invoiceNumber)) {
            random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            invoiceNumber = "INV-" + year + "-" + random;
        }

        return invoiceNumber;
    }

    @Override
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    @Override
    public void deleteOrder(Long orderId) {
        log.warn("Deleting order {}", orderId);
        orderRepository.deleteById(orderId);
    }
}
