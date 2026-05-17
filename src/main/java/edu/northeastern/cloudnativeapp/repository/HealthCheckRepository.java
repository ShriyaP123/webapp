package edu.northeastern.cloudnativeapp.repository;

import edu.northeastern.cloudnativeapp.entity.HealthChecksEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthCheckRepository
        extends JpaRepository<HealthChecksEntity, Long> {
}
