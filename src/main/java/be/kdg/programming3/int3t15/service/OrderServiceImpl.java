package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Order;
import be.kdg.programming3.int3t15.domain.OrderItem;
import be.kdg.programming3.int3t15.domain.OrderAddress;
import be.kdg.programming3.int3t15.domain.OrderPayment;
import be.kdg.programming3.int3t15.domain.OrderInvoice;
import be.kdg.programming3.int3t15.domain.OrderShipment;
import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order createOrder(User user) {
        log.info("Creating new order for user: {}", user.getId());

        Order order = new Order(user, generateOrderNumber());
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

    @Override
    public OrderAddress addBillingAddress(Order order, String name, String address, String city, String postalCode, String country) {
        log.info("Adding billing address to order {}", order.getId());

        OrderAddress billingAddress = new OrderAddress(order, "billing");
        billingAddress.setName(name);
        billingAddress.setAddress(address);
        billingAddress.setCity(city);
        billingAddress.setPostalCode(postalCode);
        billingAddress.setCountry(country);

        order.addAddress(billingAddress);
        orderRepository.save(order);

        return billingAddress;
    }

    @Override
    public OrderAddress addShippingAddress(Order order, String name, String address, String city, String postalCode, String country) {
        log.info("Adding shipping address to order {}", order.getId());

        OrderAddress shippingAddress = new OrderAddress(order, "shipping");
        shippingAddress.setName(name);
        shippingAddress.setAddress(address);
        shippingAddress.setCity(city);
        shippingAddress.setPostalCode(postalCode);
        shippingAddress.setCountry(country);

        order.addAddress(shippingAddress);
        orderRepository.save(order);

        return shippingAddress;
    }

    @Override
    public OrderPayment addPayment(Order order, String method, String reference, BigDecimal amount) {
        log.info("Adding payment to order {}", order.getId());

        OrderPayment payment = new OrderPayment(order, method, amount);
        payment.setReference(reference);
        payment.setPaidAt(LocalDateTime.now());

        order.addPayment(payment);
        orderRepository.save(order);

        return payment;
    }

    @Override
    public OrderInvoice addInvoice(Order order, String invoiceNumber) {
        log.info("Adding invoice to order {}", order.getId());

        OrderInvoice invoice = new OrderInvoice(order, invoiceNumber);

        order.addInvoice(invoice);
        orderRepository.save(order);

        return invoice;
    }

    @Override
    public OrderShipment addShipment(Order order) {
        log.info("Adding shipment to order {}", order.getId());

        OrderShipment shipment = new OrderShipment(order);

        order.addShipment(shipment);
        orderRepository.save(order);

        return shipment;
    }
}
