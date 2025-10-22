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
}
