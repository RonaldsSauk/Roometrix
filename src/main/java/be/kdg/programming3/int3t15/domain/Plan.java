package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing subscription plans offered by the company
 */
@Entity
@Table(name = "plans", schema = "rm")
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "max_devices")
    private Integer maxDevices = 10;

    @Column(name = "duration_months")
    private Integer durationMonths = 1;

    @Column(nullable = false)
    private boolean active = true;

    @Column(precision = 3, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO; // 0.00 to 1.00 (0% to 100%)

    // Feature access flags - control what features are available for this plan
    @Column(name = "access_occupancy")
    private Boolean accessOccupancy = false;

    @Column(name = "access_analytics")
    private Boolean accessAnalytics = false;

    @Column(name = "access_forecast")
    private Boolean accessForecast = false;

    @Column(name = "access_trends")
    private Boolean accessTrends = false;

    @Column(name = "access_correlation")
    private Boolean accessCorrelation = false;

    @Column(name = "access_distribution")
    private Boolean accessDistribution = false;

    @Column(name = "access_alerts")
    private Boolean accessAlerts = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("displayOrder ASC")
    private List<PlanBulletPoint> bulletPoints = new ArrayList<>();

    public Plan() {
    }

    public Plan(String name, BigDecimal price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.active = true;
        this.maxDevices = 10;
        this.durationMonths = 1;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getMaxDevices() {
        return maxDevices;
    }

    public void setMaxDevices(Integer maxDevices) {
        this.maxDevices = maxDevices;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(Integer durationMonths) {
        this.durationMonths = durationMonths;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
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

    public List<PlanBulletPoint> getBulletPoints() {
        return bulletPoints;
    }

    public void setBulletPoints(List<PlanBulletPoint> bulletPoints) {
        this.bulletPoints = bulletPoints;
    }

    // Feature access getters and setters
    public Boolean getAccessOccupancy() {
        return accessOccupancy;
    }

    public void setAccessOccupancy(Boolean accessOccupancy) {
        this.accessOccupancy = accessOccupancy;
    }

    public Boolean getAccessAnalytics() {
        return accessAnalytics;
    }

    public void setAccessAnalytics(Boolean accessAnalytics) {
        this.accessAnalytics = accessAnalytics;
    }

    public Boolean getAccessForecast() {
        return accessForecast;
    }

    public void setAccessForecast(Boolean accessForecast) {
        this.accessForecast = accessForecast;
    }

    public Boolean getAccessTrends() {
        return accessTrends;
    }

    public void setAccessTrends(Boolean accessTrends) {
        this.accessTrends = accessTrends;
    }

    public Boolean getAccessCorrelation() {
        return accessCorrelation;
    }

    public void setAccessCorrelation(Boolean accessCorrelation) {
        this.accessCorrelation = accessCorrelation;
    }

    public Boolean getAccessDistribution() {
        return accessDistribution;
    }

    public void setAccessDistribution(Boolean accessDistribution) {
        this.accessDistribution = accessDistribution;
    }

    public Boolean getAccessAlerts() {
        return accessAlerts;
    }

    public void setAccessAlerts(Boolean accessAlerts) {
        this.accessAlerts = accessAlerts;
    }

    // Convenience methods for checking access
    public boolean hasAccessOccupancy() {
        return Boolean.TRUE.equals(accessOccupancy);
    }

    public boolean hasAccessAnalytics() {
        return Boolean.TRUE.equals(accessAnalytics);
    }

    public boolean hasAccessForecast() {
        return Boolean.TRUE.equals(accessForecast);
    }

    public boolean hasAccessTrends() {
        return Boolean.TRUE.equals(accessTrends);
    }

    public boolean hasAccessCorrelation() {
        return Boolean.TRUE.equals(accessCorrelation);
    }

    public boolean hasAccessDistribution() {
        return Boolean.TRUE.equals(accessDistribution);
    }

    public boolean hasAccessAlerts() {
        return Boolean.TRUE.equals(accessAlerts);
    }
}

