package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "externaldata", schema = "rm")
public class ExternalData {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "external_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "external_temperature") private Double externalTemperature;
    @Column(name = "external_humidity")    private Double externalHumidity;
    @Column(name = "external_source")      private String externalSource;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Double getExternalTemperature() {
        return externalTemperature;
    }

    public void setExternalTemperature(Double externalTemperature) {
        this.externalTemperature = externalTemperature;
    }

    public Double getExternalHumidity() {
        return externalHumidity;
    }

    public void setExternalHumidity(Double externalHumidity) {
        this.externalHumidity = externalHumidity;
    }

    public String getExternalSource() {
        return externalSource;
    }

    public void setExternalSource(String externalSource) {
        this.externalSource = externalSource;
    }
}
