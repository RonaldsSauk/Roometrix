package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity representing sensor readings from IoT devices.
 * Each reading captures a snapshot of environmental conditions at a specific time.
 *
 * <p>Data is collected from external IoT devices and stored in the database.
 * This class maps to the {@code rm.sensorreadings} table.</p>
 *
 * <p>Available measurements:</p>
 * <ul>
 *   <li>Temperature (°C)</li>
 *   <li>Humidity (%)</li>
 *   <li>CO2 (ppm)</li>
 *   <li>Noise (dB)</li>
 *   <li>TVOC (ppb)</li>
 *   <li>Occupancy (count)</li>
 * </ul>
 *
 * <p>Each measurement has {@code _last} (latest reading) and {@code _avg} (average)
 * variants, plus optional {@code _label} for categorization.</p>
 *
 * <p><b>Note:</b> The device_id is stored as a simple Long, not a foreign key,
 * to preserve historical data even after device deletion.</p>
 *
 * @see Device
 * @see ThresholdConstants
 */
@Entity
@Table(name = "sensorreadings", schema = "rm")
public class SensorData {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reading_id")
    private Long id;

    // Device ID stored without foreign key to preserve data after device deletion
    // Device information can be retrieved via deviceId field

    @Column(name = "device_id")
    private Long deviceId;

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


    public Long getDeviceId() {
        return deviceId;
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

    // Setters for averaged data creation
    public void setTemperatureLast(Double temperatureLast) {
        this.temperatureLast = temperatureLast;
    }

    public void setHumidityLast(Double humidityLast) {
        this.humidityLast = humidityLast;
    }

    public void setCo2Last(Double co2Last) {
        this.co2Last = co2Last;
    }

    public void setNoiseLast(Double noiseLast) {
        this.noiseLast = noiseLast;
    }

    public void setOccupancyLast(Integer occupancyLast) {
        this.occupancyLast = occupancyLast;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
