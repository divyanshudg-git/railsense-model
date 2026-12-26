package com.divyanshu.jobtrack.user;

import java.time.OffsetDateTime;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_users")
public class AppUser {
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 320) private String email;
    @Column(name = "password_hash", nullable = false, length = 100) private String passwordHash;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;

    protected AppUser() {}
    public AppUser(String email, String passwordHash) { this.id = UUID.randomUUID(); this.email = email; this.passwordHash = passwordHash; }
    @PrePersist void beforeInsert() { if (createdAt == null) createdAt = OffsetDateTime.now(); }
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
