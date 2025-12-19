package be.kdg.programming3.int3t15.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

/**
 * Entity representing marketing bullet points for products or plans.
 * A bullet point belongs to either a Plan or a Product (one or the other, not both).
 */
@Entity
@Table(name = "bullet_points", schema = "rm")
public class BulletPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bullet_point_id")
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private String text;

    @Column(name = "display_order")
    private Integer displayOrder;

    public BulletPoint() {
    }

    /**
     * Create a bullet point for a Plan
     */
    public BulletPoint(Plan plan, String text, Integer displayOrder) {
        this.plan = plan;
        this.text = text;
        this.displayOrder = displayOrder;
    }

    /**
     * Create a bullet point for a Product
     */
    public BulletPoint(Product product, String text, Integer displayOrder) {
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

    public Plan getPlan() {
        return plan;
    }

    public void setPlan(Plan plan) {
        this.plan = plan;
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

