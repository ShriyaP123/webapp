package edu.northeastern.cloudnativeapp.service;

import edu.northeastern.cloudnativeapp.entity.HealthChecksEntity;
import edu.northeastern.cloudnativeapp.repository.HealthCheckRepository;
import org.springframework.stereotype.Service;

@Service
public class HealthCheckService {

    private final HealthCheckRepository repository;

    public HealthCheckService(HealthCheckRepository repository) {
        this.repository = repository;
    }

    public void recordHealthCheck() {
        repository.save(new HealthChecksEntity());
    }
}
