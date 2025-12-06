package be.kdg.programming3.int3t15.domain;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Session-based cart item (not persisted to database)
 */
public class CartItem implements Serializable {
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private String productIcon;

    public CartItem() {
    }

    public CartItem(Product product, Integer quantity) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.quantity = quantity;

        // Calculate price with discount if applicable
        BigDecimal price = product.getBasePrice();
        if (product.getDiscount() != null && product.getDiscount().compareTo(BigDecimal.ZERO) > 0) {
            price = price.multiply(BigDecimal.ONE.subtract(product.getDiscount()));
        }
        this.unitPrice = price;
    }

    public BigDecimal getTotalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // Getters and Setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getProductIcon() { return productIcon; }
    public void setProductIcon(String productIcon) { this.productIcon = productIcon; }
}

