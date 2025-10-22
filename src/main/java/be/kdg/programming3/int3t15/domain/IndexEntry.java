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

    @Column(name = "comfort_index") private Double comfortIndex;
    @Column(name = "comfort_label") private String comfortLabel;
    @Column(name = "safety_index")  private Double safetyIndex;
    @Column(name = "safety_label")  private String safetyLabel;

}
