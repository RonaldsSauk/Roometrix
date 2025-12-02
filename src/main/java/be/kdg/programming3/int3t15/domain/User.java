package be.kdg.programming3.int3t15.domain;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity representing a user in the Roometrix system.
 *
 */
@Entity
@Table(name = "users", schema = "rm")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;
    @Column(nullable = false) private String username;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    @Column(nullable = false) private String role;
    @Column(name = "reset_token") private String resetToken;
    @Column(name = "token_expire_at") private LocalDateTime tokenExpireAt;
    @Column(name = "created_at") private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;

    public User(String username, String email, String password, String role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    public User() {
    }
    public Long getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
    public String getRole() {
        return role;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public void setRole(String role) {
        this.role = role;
    }
    public String getResetToken() {
        return resetToken;
    }
    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }
    public LocalDateTime getTokenExpireAt() {
        return tokenExpireAt;
    }
    public void setTokenExpireAt(LocalDateTime tokenExpireAt) {
        this.tokenExpireAt = tokenExpireAt;
    }

}
