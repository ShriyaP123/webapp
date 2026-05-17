package edu.northeastern.cloudnativeapp.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "verification_tokens")
public class VerificationTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The token UUID sent in the email link
    @Column(nullable = false, unique = true)
    private String token;

    // The user this token belongs to
    @Column(nullable = false)
    private String email;

    // When the token expires — set to 2 minutes from creation
    @Column(nullable = false)
    private Instant expiresAt;

    // Whether the user already used this token
    @Column(nullable = false)
    private boolean used = false;

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public Long getId() { return id; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
}