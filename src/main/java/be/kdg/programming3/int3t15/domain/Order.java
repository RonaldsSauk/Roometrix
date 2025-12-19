package be.kdg.programming3.int3t15.domain;

import be.kdg.programming3.int3t15.domain.Enums.OrderStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a customer order in the Roometrix system.
 * Orders can contain products (devices, sensors).
 *
 * <p>Order lifecycle:</p>
 * <ul>
 *   <li>PENDING - Order created, awaiting payment</li>
 *   <li>CONFIRMED - Payment received, order confirmed</li>
 *   <li>PROCESSING - Order is being prepared</li>
 *   <li>SHIPPED - Order has been shipped (for physical products)</li>
 *   <li>DELIVERED - Order delivered to customer</li>
 *   <li>CANCELLED - Order was cancelled</li>
 *   <li>REFUNDED - Order was refunded</li>
 * </ul>
 *
 * @see OrderItem
 * @see OrderAddress
 * @see OrderPayment
 * @see OrderInvoice
 * @see OrderShipment
 * @see User
 * @see OrderStatus
 */
@Entity
@Table(name = "orders", schema = "rm")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "order_number", nullable = false, unique = true, length = 50)
    private String orderNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 10, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "currency", length = 3)
    private String currency = "EUR";

    @Column(name = "customer_notes", columnDefinition = "TEXT")
    private String customerNotes;

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Order items
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<OrderItem> items = new ArrayList<>();

    // Order addresses (billing and shipping)
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderAddress> addresses = new ArrayList<>();

    // Order payments
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderPayment> payments = new ArrayList<>();

    // Order invoices
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderInvoice> invoices = new ArrayList<>();

    // Order shipments
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderShipment> shipments = new ArrayList<>();

    // Constructors
    public Order() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Order(User user, String orderNumber) {
        this();
        this.user = user;
        this.orderNumber = orderNumber;
    }

    // Lifecycle callbacks
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        recalculateTotals();
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        recalculateTotals();
    }

    public void recalculateTotals() {
        this.subtotal = items.stream()
                .map(item -> {
                    BigDecimal price = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
                    int qty = item.getQuantity() != null ? item.getQuantity() : 0;
                    return price.multiply(new BigDecimal(qty));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate tax (21% VAT for Belgium)
        BigDecimal taxRate = new BigDecimal("0.21");
        this.taxAmount = this.subtotal.multiply(taxRate);

        // Total = subtotal + tax - discount
        BigDecimal discount = this.discountAmount != null ? this.discountAmount : BigDecimal.ZERO;
        this.totalAmount = this.subtotal.add(this.taxAmount).subtract(discount);
    }

    public void addAddress(OrderAddress address) {
        addresses.add(address);
        address.setOrder(this);
    }

    public void addPayment(OrderPayment payment) {
        payments.add(payment);
        payment.setOrder(this);
    }

    public void addInvoice(OrderInvoice invoice) {
        invoices.add(invoice);
        invoice.setOrder(this);
    }

    public void addShipment(OrderShipment shipment) {
        shipments.add(shipment);
        shipment.setOrder(this);
    }

    /**
     * Get the billing address entity from the addresses collection
     */
    public OrderAddress getBillingAddress() {
        return addresses.stream()
                .filter(a -> "billing".equalsIgnoreCase(a.getType()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get the shipping address entity from the addresses collection
     */
    public OrderAddress getShippingAddress() {
        return addresses.stream()
                .filter(a -> "shipping".equalsIgnoreCase(a.getType()))
                .findFirst()
                .orElse(null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCustomerNotes() {
        return customerNotes;
    }

    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public List<OrderAddress> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<OrderAddress> addresses) {
        this.addresses = addresses;
    }

    public List<OrderPayment> getPayments() {
        return payments;
    }

    public void setPayments(List<OrderPayment> payments) {
        this.payments = payments;
    }

    public List<OrderInvoice> getInvoices() {
        return invoices;
    }

    public void setInvoices(List<OrderInvoice> invoices) {
        this.invoices = invoices;
    }

    public List<OrderShipment> getShipments() {
        return shipments;
    }

    public void setShipments(List<OrderShipment> shipments) {
        this.shipments = shipments;
    }
}
