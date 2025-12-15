package be.kdg.programming3.int3t15.domain;
import be.kdg.programming3.int3t15.domain.Enums.OrderItemType;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name = "order_items", schema = "rm")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 20)
    private OrderItemType itemType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private Plan plan;
    @Column(name = "item_name", nullable = false, length = 200)
    private String itemName;
    @Column(name = "item_description", columnDefinition = "TEXT")
    private String itemDescription;
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    @Column(name = "discount_percent", precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    @Column(name = "billing_cycle", length = 20)
    private String billingCycle;
    @Column(name = "duration_months")
    private Integer durationMonths;
    public OrderItem() {}
    public OrderItem(Order order, Product product, Integer quantity) {
        this.order = order;
        this.product = product;
        this.itemType = OrderItemType.PRODUCT;
        this.itemName = product.getName();
        this.itemDescription = product.getDescription();
        this.quantity = quantity;
        this.unitPrice = product.getBasePrice();
        calculateTotalPrice();
    }
    public OrderItem(Order order, Plan plan, String billingCycle) {
        this.order = order;
        this.plan = plan;
        this.itemType = OrderItemType.SUBSCRIPTION;
        this.itemName = plan.getName() + " Subscription";
        this.itemDescription = plan.getDescription();
        this.quantity = 1;
        this.unitPrice = plan.getPrice();
        this.billingCycle = billingCycle;
        this.durationMonths = plan.getDurationMonths();
        if (plan.getDiscount() != null && plan.getDiscount().compareTo(BigDecimal.ZERO) > 0) {
            this.discountPercent = plan.getDiscount().multiply(new BigDecimal("100"));
        }
        calculateTotalPrice();
    }
    public void calculateTotalPrice() {
        BigDecimal basePrice = this.unitPrice.multiply(new BigDecimal(this.quantity));
        if (this.discountPercent != null && this.discountPercent.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountMultiplier = BigDecimal.ONE.subtract(
                    this.discountPercent.divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP)
            );
            this.totalPrice = basePrice.multiply(discountMultiplier);
        } else {
            this.totalPrice = basePrice;
        }
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public OrderItemType getItemType() { return itemType; }
    public void setItemType(OrderItemType itemType) { this.itemType = itemType; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public Plan getPlan() { return plan; }
    public void setPlan(Plan plan) { this.plan = plan; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getItemDescription() { return itemDescription; }
    public void setItemDescription(String itemDescription) { this.itemDescription = itemDescription; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; calculateTotalPrice(); }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; calculateTotalPrice(); }
    public BigDecimal getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; calculateTotalPrice(); }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public String getBillingCycle() { return billingCycle; }
    public void setBillingCycle(String billingCycle) { this.billingCycle = billingCycle; }
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
}
