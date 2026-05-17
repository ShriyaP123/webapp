package edu.northeastern.cloudnativeapp.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "health_checks",
        indexes = {
                @Index(name = "idx_health_check_datetime", columnList = "check_datetime")
        }
)
public class HealthChecksEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "check_id")
    private Long checkId;

    @Column(
            name = "check_datetime",
            nullable = false,
            updatable = false
    )
    private Instant checkDatetime;

    @PrePersist
    protected void onCreate() {
        this.checkDatetime = Instant.now(); // UTC
    }

    // getters
    public Long getCheckId() {
        return checkId;
    }

    public Instant getCheckDatetime() {
        return checkDatetime;
    }
}
