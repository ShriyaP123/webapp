package edu.northeastern.cloudnativeapp.controller;

import edu.northeastern.cloudnativeapp.dto.ErrorResponse;
import edu.northeastern.cloudnativeapp.dto.MetaDataResponse;
import edu.northeastern.cloudnativeapp.service.AWSMetaDataService;
import edu.northeastern.cloudnativeapp.service.CloudPlatformDetector;
import edu.northeastern.cloudnativeapp.service.GCPMetaDataService;
import edu.northeastern.cloudnativeapp.service.MetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1")
public class MetaDataController {

    private static final Logger log = LoggerFactory.getLogger(MetaDataController.class);

    @Autowired private CloudPlatformDetector platformDetector;
    @Autowired private GCPMetaDataService gcpService;
    @Autowired private AWSMetaDataService awsService;
    @Autowired private MetricsService metrics;

    // ── GET /v1/metadata ──────────────────────────────────────────────────────
    @GetMapping("/metadata")
    public ResponseEntity<?> getMetadata(
            @RequestBody(required = false) String body,
            @RequestParam(required = false) Map<String, String> allParams) {

        long start = System.currentTimeMillis();
        metrics.count("api.metadata.get.count");
        log.info("GET /v1/metadata — request received");

        if (body != null && !body.isEmpty()) {
            log.warn("GET /v1/metadata — rejected: request body is not allowed");
            metrics.timing("api.metadata.get.duration", System.currentTimeMillis() - start);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .body(new ErrorResponse("Request body not allowed", 400));
        }

        if (allParams != null && !allParams.isEmpty()) {
            log.warn("GET /v1/metadata — rejected: query parameters are not allowed");
            metrics.timing("api.metadata.get.duration", System.currentTimeMillis() - start);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .body(new ErrorResponse("Query parameters not allowed", 400));
        }

        try {
            String platform = platformDetector.detectPlatform();
            log.info("GET /v1/metadata — detected platform: {}", platform);

            if ("none".equals(platform)) {
                log.warn("GET /v1/metadata — no cloud platform detected, returning 503");
                metrics.timing("api.metadata.get.duration", System.currentTimeMillis() - start);
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .header("Cache-Control", "no-cache, no-store, must-revalidate")
                        .header("Pragma", "no-cache")
                        .body(new ErrorResponse(
                                "Unable to detect cloud platform. Service only available on AWS or GCP.", 503));
            }

            MetaDataResponse response = new MetaDataResponse();
            response.setCloudPlatform(platform);

            if ("gcp".equals(platform)) {
                response.setInstanceId(gcpService.getInstanceId());
                response.setRegion(gcpService.getRegion());
                response.setMachineType(gcpService.getMachineType());
                response.setNetworkInterfaces(gcpService.getNetworkInterfaces());
            } else if ("aws".equals(platform)) {
                response.setInstanceId(awsService.getInstanceId());
                response.setRegion(awsService.getRegion());
                response.setMachineType(awsService.getMachineType());
                response.setNetworkInterfaces(awsService.getNetworkInterfaces());
            }

            metrics.timing("api.metadata.get.duration", System.currentTimeMillis() - start);
            log.info("GET /v1/metadata — returned metadata for platform: {} in {}ms",
                    platform, System.currentTimeMillis() - start);
            return ResponseEntity.ok()
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .body(response);

        } catch (Exception e) {
            metrics.timing("api.metadata.get.duration", System.currentTimeMillis() - start);
            log.error("GET /v1/metadata — failed to retrieve metadata: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .body(new ErrorResponse("Failed to retrieve metadata: " + e.getMessage(), 503));
        }
    }

    // ── Handle all non-GET methods ────────────────────────────────────────────
    @RequestMapping(
            value = "/metadata",
            method = {RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE,
                    RequestMethod.PATCH, RequestMethod.HEAD, RequestMethod.OPTIONS}
    )
    public ResponseEntity<?> methodNotAllowed() {
        log.warn("GET /v1/metadata — method not allowed");
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .header("Cache-Control", "no-cache, no-store, must-revalidate")
                .header("Pragma", "no-cache")
                .header("Allow", "GET")
                .body(new ErrorResponse("Method not allowed", 405));
    }
}