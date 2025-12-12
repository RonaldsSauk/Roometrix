package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

/**
 * Entity representing a room within a {@link Location}.
 * Rooms are the primary container for {@link Device}s and sensor readings.
 *
 * <p>Each room belongs to a specific user and location, and can contain
 * multiple devices that collect sensor data (temperature, humidity, CO2, etc.).</p>
 *
 * <p>Room capacity is used for occupancy calculations and alerts.</p>
 *
 * @see Location
 * @see Device
 * @see User
 */
@Entity
@Table(name = "rooms", schema = "rm")

public class Room {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long id;

    @Column(name = "room_number")
    private String roomNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private int floor;
    private int capacity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
