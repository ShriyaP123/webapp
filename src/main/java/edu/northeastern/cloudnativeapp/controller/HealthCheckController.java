package edu.northeastern.cloudnativeapp.controller;

import edu.northeastern.cloudnativeapp.service.HealthCheckService;
import edu.northeastern.cloudnativeapp.service.MetricsService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class HealthCheckController {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckController.class);

    private final HealthCheckService healthCheckService;
    private final MetricsService metrics;

    public HealthCheckController(HealthCheckService healthCheckService, MetricsService metrics) {
        this.healthCheckService = healthCheckService;
        this.metrics = metrics;
    }

    @GetMapping("/healthz")
    public ResponseEntity<Void> health(HttpServletRequest request) {

        long start = System.currentTimeMillis();
        metrics.count("api.healthz.get.count");
        log.info("GET /healthz — health check requested");

        if (request.getContentLength() > 0) {
            log.warn("GET /healthz — rejected: request body is not allowed");
            metrics.timing("api.healthz.get.duration", System.currentTimeMillis() - start);
            return ResponseEntity.badRequest().build();
        }

        try {
            healthCheckService.recordHealthCheck();
            metrics.timing("api.healthz.get.duration", System.currentTimeMillis() - start);
            log.info("GET /healthz — database reachable, returning 200 in {}ms",
                    System.currentTimeMillis() - start);
            return ResponseEntity.ok()
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .build();

        } catch (Exception e) {
            metrics.timing("api.healthz.get.duration", System.currentTimeMillis() - start);
            log.error("GET /healthz — database unreachable, returning 503: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .build();
        }
    }

    @RequestMapping(
            value = "/healthz",
            method = {RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH,
                    RequestMethod.DELETE, RequestMethod.HEAD}
    )
    public ResponseEntity<Void> methodNotAllowed() {
        log.warn("GET /healthz — method not allowed");
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
    }
}