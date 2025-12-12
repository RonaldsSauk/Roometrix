package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "indices", schema = "rm")
public class IndexEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "index_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "comfort_index")
    private Double comfortIndex;
    
    @Column(name = "comfort_label")
    private String comfortLabel;
    
    @Column(name = "safety_index")
    private Double safetyIndex;
    
    @Column(name = "safety_label")
    private String safetyLabel;

    public IndexEntry() {
    }

    public IndexEntry(Room room, Double comfortIndex, String comfortLabel, Double safetyIndex, String safetyLabel) {
        this.room = room;
        this.timestamp = LocalDateTime.now();
        this.comfortIndex = comfortIndex;
        this.comfortLabel = comfortLabel;
        this.safetyIndex = safetyIndex;
        this.safetyLabel = safetyLabel;
    }

    @PrePersist
    protected void onCreate() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Double getComfortIndex() {
        return comfortIndex;
    }

    public void setComfortIndex(Double comfortIndex) {
        this.comfortIndex = comfortIndex;
    }

    public String getComfortLabel() {
        return comfortLabel;
    }

    public void setComfortLabel(String comfortLabel) {
        this.comfortLabel = comfortLabel;
    }

    public Double getSafetyIndex() {
        return safetyIndex;
    }

    public void setSafetyIndex(Double safetyIndex) {
        this.safetyIndex = safetyIndex;
    }

    public String getSafetyLabel() {
        return safetyLabel;
    }

    public void setSafetyLabel(String safetyLabel) {
        this.safetyLabel = safetyLabel;
    }
}

