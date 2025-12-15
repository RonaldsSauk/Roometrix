package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.OrderItemRepository;
import be.kdg.programming3.int3t15.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }
}
