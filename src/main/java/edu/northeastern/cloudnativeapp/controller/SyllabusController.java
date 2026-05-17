package edu.northeastern.cloudnativeapp.controller;

import edu.northeastern.cloudnativeapp.dto.SyllabusResponse;
import edu.northeastern.cloudnativeapp.service.MetricsService;
import edu.northeastern.cloudnativeapp.service.SyllabusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;

@RestController
@RequestMapping("/v1/courses/{courseId}/syllabus")
public class SyllabusController {

    private static final Logger log = LoggerFactory.getLogger(SyllabusController.class);

    private final SyllabusService syllabusService;
    private final MetricsService metrics;

    public SyllabusController(SyllabusService syllabusService, MetricsService metrics) {
        this.syllabusService = syllabusService;
        this.metrics = metrics;
    }

    // ── POST /v1/courses/{courseId}/syllabus — upload ─────────────────────────
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SyllabusResponse> uploadSyllabus(
            @PathVariable String courseId,
            @RequestParam("file") MultipartFile file) throws IOException {

        long start = System.currentTimeMillis();
        metrics.count("api.syllabus.upload.count");
        log.info("POST /v1/courses/{}/syllabus — upload requested, file: {}, size: {} bytes",
                courseId, file.getOriginalFilename(), file.getSize());

        try {
            SyllabusResponse resp = syllabusService.uploadSyllabus(courseId, file);
            URI location = URI.create("/v1/courses/" + courseId + "/syllabus");
            metrics.timing("api.syllabus.upload.duration", System.currentTimeMillis() - start);
            log.info("POST /v1/courses/{}/syllabus — uploaded successfully to S3 in {}ms",
                    courseId, System.currentTimeMillis() - start);
            return ResponseEntity.created(location).body(resp);

        } catch (IOException e) {
            metrics.timing("api.syllabus.upload.duration", System.currentTimeMillis() - start);
            log.error("POST /v1/courses/{}/syllabus — I/O error during upload: {}", courseId, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            metrics.timing("api.syllabus.upload.duration", System.currentTimeMillis() - start);
            log.error("POST /v1/courses/{}/syllabus — unexpected error during upload: {}", courseId, e.getMessage(), e);
            throw e;
        }
    }

    // ── GET /v1/courses/{courseId}/syllabus — fetch metadata ──────────────────
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SyllabusResponse> getSyllabus(@PathVariable String courseId) {

        long start = System.currentTimeMillis();
        metrics.count("api.syllabus.get.count");
        log.info("GET /v1/courses/{}/syllabus — fetch requested", courseId);

        try {
            SyllabusResponse resp = syllabusService.getSyllabus(courseId);
            metrics.timing("api.syllabus.get.duration", System.currentTimeMillis() - start);
            log.info("GET /v1/courses/{}/syllabus — returned in {}ms",
                    courseId, System.currentTimeMillis() - start);
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            metrics.timing("api.syllabus.get.duration", System.currentTimeMillis() - start);
            log.error("GET /v1/courses/{}/syllabus — error: {}", courseId, e.getMessage(), e);
            throw e;
        }
    }

    // ── DELETE /v1/courses/{courseId}/syllabus ────────────────────────────────
    @DeleteMapping
    public ResponseEntity<Void> deleteSyllabus(@PathVariable String courseId) {

        long start = System.currentTimeMillis();
        metrics.count("api.syllabus.delete.count");
        log.info("DELETE /v1/courses/{}/syllabus — delete requested", courseId);

        try {
            syllabusService.deleteSyllabus(courseId);
            metrics.timing("api.syllabus.delete.duration", System.currentTimeMillis() - start);
            log.info("DELETE /v1/courses/{}/syllabus — deleted in {}ms",
                    courseId, System.currentTimeMillis() - start);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            metrics.timing("api.syllabus.delete.duration", System.currentTimeMillis() - start);
            log.error("DELETE /v1/courses/{}/syllabus — error: {}", courseId, e.getMessage(), e);
            throw e;
        }
    }
}