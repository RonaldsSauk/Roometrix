package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

/**
 * Entity representing bullet points for plans
 * @deprecated Use {@link BulletPoint} instead. This entity is kept for backward compatibility
 * and will be removed in a future version.
 */
@Deprecated
@Entity
@Table(name = "plan_bullet_points", schema = "rm")
public class PlanBulletPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bullet_point_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @Column(nullable = false)
    private String text;

    @Column(name = "display_order")
    private Integer displayOrder;

    public PlanBulletPoint() {
    }

    public PlanBulletPoint(Plan plan, String text, Integer displayOrder) {
        this.plan = plan;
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

