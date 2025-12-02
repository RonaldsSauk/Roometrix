package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sensorreadings", schema = "rm")
public class SensorData {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reading_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    // Keep sensor_id for backward compatibility during migration
    @Column(name = "sensor_id", insertable = false, updatable = false)
    private Long sensorId;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "data_label")
    private String dataLabel;

    @Column(name = "temperature_last") private Double temperatureLast;
    @Column(name = "humidity_last")    private Double humidityLast;
    @Column(name = "co2_last")         private Double co2Last;
    @Column(name = "noise_last")       private Double noiseLast;
    @Column(name = "tvoc_last")        private Double tvocLast;
    @Column(name = "occupancy_last")   private Integer occupancyLast;

    @Column(name = "temperature_avg") private Double temperatureAvg;
    @Column(name = "humidity_avg")    private Double humidityAvg;
    @Column(name = "co2_avg")         private Double co2Avg;
    @Column(name = "noise_avg")       private Double noiseAvg;
    @Column(name = "tvoc_avg")        private Double tvocAvg;
    @Column(name = "occupancy_avg")   private Double occupancyAvg;

    @Column(name = "temperature_label") private String temperatureLabel;
    @Column(name = "humidity_label")    private String humidityLabel;
    @Column(name = "co2_label")         private String co2Label;
    @Column(name = "noise_label")       private String noiseLabel;
    @Column(name = "tvoc_label")        private String tvocLabel;
    @Column(name = "occupancy_label")   private String occupancyLabel;


    public Long getId() {
        return id;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public Long getSensorId() {
        return sensorId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDataLabel() {
        return dataLabel;
    }

    public Double getTemperatureLast() {
        return temperatureLast;
    }

    public Double getHumidityLast() {
        return humidityLast;
    }

    public Double getCo2Last() {
        return co2Last;
    }

    public Double getNoiseLast() {
        return noiseLast;
    }

    public Double getTvocLast() {
        return tvocLast;
    }

    public Integer getOccupancyLast() {
        return occupancyLast;
    }

    public Double getTemperatureAvg() {
        return temperatureAvg;
    }

    public Double getHumidityAvg() {
        return humidityAvg;
    }

    public Double getCo2Avg() {
        return co2Avg;
    }

    public Double getNoiseAvg() {
        return noiseAvg;
    }

    public Double getTvocAvg() {
        return tvocAvg;
    }

    public Double getOccupancyAvg() {
        return occupancyAvg;
    }

    public String getTemperatureLabel() {
        return temperatureLabel;
    }

    public String getHumidityLabel() {
        return humidityLabel;
    }

    public String getCo2Label() {
        return co2Label;
    }

    public String getNoiseLabel() {
        return noiseLabel;
    }

    public String getTvocLabel() {
        return tvocLabel;
    }

    public String getOccupancyLabel() {
        return occupancyLabel;
    }
}
