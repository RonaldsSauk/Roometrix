package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.OrderAddress;
import be.kdg.programming3.int3t15.domain.OrderPayment;
import be.kdg.programming3.int3t15.domain.OrderInvoice;
import be.kdg.programming3.int3t15.domain.OrderShipment;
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
     * Generate unique order number
     */
    String generateOrderNumber();

    /**
     * Save order
     */
    Order saveOrder(Order order);

    /**
     * Add billing address to order
     */
    OrderAddress addBillingAddress(Order order, String name, String address, String city, String postalCode, String country);

    /**
     * Add shipping address to order
     */
    OrderAddress addShippingAddress(Order order, String name, String address, String city, String postalCode, String country);

    /**
     * Add payment to order
     */
    OrderPayment addPayment(Order order, String method, String reference, java.math.BigDecimal amount);

    /**
     * Add invoice to order
     */
    OrderInvoice addInvoice(Order order, String invoiceNumber);

    /**
     * Add shipment to order
     */
    OrderShipment addShipment(Order order);
}
