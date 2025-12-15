package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.User;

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
     * Add a product item to an order
     */
    OrderItem addProductToOrder(Order order, Product product, int quantity);

    /**
     * Add a subscription plan to an order
     */
    OrderItem addPlanToOrder(Order order, Plan plan, String billingCycle);


    /**
     * Generate unique order number
     */
    String generateOrderNumber();

    /**
     * Save order
     */
    Order saveOrder(Order order);

}
