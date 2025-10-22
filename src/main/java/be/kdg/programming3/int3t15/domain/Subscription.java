package be.kdg.programming3.int3t15.domain;

import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.domain.Enums.SubscriptionType;

import java.time.LocalDate;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions", schema = "rm")

public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "plan_code", nullable = false)
    @Enumerated(EnumType.STRING)
    private SubscriptionType subscriptionType;

    @Column(name = "start_date", nullable = false) private LocalDate startDate;

    @Column(name = "end_date") private LocalDate endDate;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @Column(name = "trial_end_date") private LocalDate trialEndDate;

    @Column(name = "created_at") private java.time.LocalDateTime createdAt;
    @Column(name = "updated_at") private java.time.LocalDateTime updatedAt;

}
