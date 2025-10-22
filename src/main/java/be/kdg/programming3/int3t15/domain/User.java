package be.kdg.programming3.int3t15.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "users", schema = "rm")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(nullable = false, unique = true) private String username;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    @Column(nullable = false) private String role;
}
