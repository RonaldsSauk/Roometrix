package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

/**
 * Entity representing bullet points for products
 * @deprecated Use {@link BulletPoint} instead. This entity is kept for backward compatibility
 * and will be removed in a future version.
 */
@Deprecated
@Entity
@Table(name = "product_bullet_points", schema = "rm")
public class ProductBulletPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bullet_point_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String text;

    @Column(name = "display_order")
    private Integer displayOrder;

    public ProductBulletPoint() {
    }

    public ProductBulletPoint(Product product, String text, Integer displayOrder) {
        this.product = product;
        this.text = text;
        this.displayOrder = displayOrder;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}

