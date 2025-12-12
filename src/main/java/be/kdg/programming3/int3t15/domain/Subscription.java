package be.kdg.programming3.int3t15.domain;

import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;

import java.time.LocalDate;
import jakarta.persistence.*;

/**
 * Entity representing a user's subscription to a plan.
 * Links a {@link User} to a {@link Plan} with billing and status information.
 *
 * <p>Subscription lifecycle:</p>
 * <ul>
 *   <li>ACTIVE - Subscription is currently valid</li>
 *   <li>TRIAL - User is in trial period</li>
 *   <li>PENDING_DOWNGRADE - Downgrade scheduled for end of billing period</li>
 *   <li>CANCELLED - Subscription has been terminated</li>
 *   <li>EXPIRED - Subscription period has ended</li>
 * </ul>
 *
 * <p>The {@code planCode} field stores a string identifier for the plan,
 * while {@code plan} references the actual {@link Plan} entity.</p>
 *
 * @see Plan
 * @see User
 * @see SubscriptionStatus
 */
@Entity
@Table(name = "subscriptions", schema = "rm")

public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @Column(name = "plan_code", nullable = false, length = 50)
    private String planCode;

    @Column(name = "start_date", nullable = false) private LocalDate startDate;

    @Column(name = "end_date") private LocalDate endDate;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @Column(name = "trial_end_date") private LocalDate trialEndDate;

    @Column(name = "billing_cycle", length = 20)
    private String billingCycle = "MONTHLY"; // MONTHLY, QUARTERLY, YEARLY

    @Column(name = "payment_method", length = 20)
    private String paymentMethod; // CARD, PAYPAL, BANCONTACT

    @Column(name = "created_at") private java.time.LocalDateTime createdAt;
    @Column(name = "updated_at") private java.time.LocalDateTime updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Plan getPlan() { return plan; }
    public void setPlan(Plan plan) { this.plan = plan; }

    public String getPlanCode() { return planCode; }
    public void setPlanCode(String planCode) { this.planCode = planCode; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }

    public LocalDate getTrialEndDate() { return trialEndDate; }
    public void setTrialEndDate(LocalDate trialEndDate) { this.trialEndDate = trialEndDate; }

    public String getBillingCycle() { return billingCycle; }
    public void setBillingCycle(String billingCycle) { this.billingCycle = billingCycle; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }

    public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
