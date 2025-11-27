package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

/**
 * Entity representing bullet points for subscription plans
 */
@Entity
@Table(name = "subscription_plan_bullet_points", schema = "rm")
public class SubscriptionPlanBulletPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bullet_point_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan subscriptionPlan;

    @Column(nullable = false)
    private String text;

    @Column(name = "display_order")
    private Integer displayOrder;

    public SubscriptionPlanBulletPoint() {
    }

    public SubscriptionPlanBulletPoint(SubscriptionPlan subscriptionPlan, String text, Integer displayOrder) {
        this.subscriptionPlan = subscriptionPlan;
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

    public SubscriptionPlan getSubscriptionPlan() {
        return subscriptionPlan;
    }

    public void setSubscriptionPlan(SubscriptionPlan subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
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

