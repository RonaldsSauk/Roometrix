package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

/**
 * Entity representing a physical location in the Roometrix system.
 * Locations are used to group rooms and can include geographic coordinates.
 *
 * <p>A location typically represents a building, campus, or office site.
 * Each location can have multiple {@link Room}s associated with it.</p>
 *
 * <p>Example uses:</p>
 * <ul>
 *   <li>Office Building A - Main Campus</li>
 *   <li>Warehouse - Industrial Zone</li>
 *   <li>Data Center - Location with lat/lon for weather integration</li>
 * </ul>
 *
 * @see Room
 * @see User
 */
@Entity
@Table(name = "locations", schema = "rm")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Long id;

    @Column(name = "location_code", unique = true)
    private String locationCode;

    private String name;
    private Double lat;
    private Double lon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
