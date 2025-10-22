package be.kdg.programming3.int3t15.domain;

import be.kdg.programming3.int3t15.domain.Enums.SensorType;
import jakarta.persistence.*;

@Entity
@Table(name = "sensors", schema = "rm")
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sensor_id")
    private Long id;

    @Column(name = "sensor_type", nullable = false)
    private SensorType type;

    @Column(name = "sensor_model")
    private String model;

    @Column(name = "sensor_status")
    private String status;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    private String name;

    public Long getId() {
        return id;
    }

    public SensorType getType() {
        return type;
    }

    public String getModel() {
        return model;
    }

    public String getStatus() {
        return status;
    }

    public Room getRoom() {
        return room;
    }

    public String getName() {
        return name;
    }
}
