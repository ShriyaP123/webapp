package edu.northeastern.cloudnativeapp.controller;

import edu.northeastern.cloudnativeapp.dto.CourseCreateRequest;
import edu.northeastern.cloudnativeapp.dto.CourseResponse;
import edu.northeastern.cloudnativeapp.dto.CourseUpdateRequest;
import edu.northeastern.cloudnativeapp.service.CourseService;
import edu.northeastern.cloudnativeapp.service.MetricsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/courses")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;
    private final MetricsService metrics;

    public CourseController(CourseService courseService, MetricsService metrics) {
        this.courseService = courseService;
        this.metrics = metrics;
    }

    // ── GET /v1/courses ───────────────────────────────────────────────────────
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CourseResponse>> getAllCourses() {

        long start = System.currentTimeMillis();
        metrics.count("api.courses.list.count");
        log.info("GET /v1/courses — fetching all courses");

        try {
            List<CourseResponse> courses = courseService.getAllCourses();
            metrics.timing("api.courses.list.duration", System.currentTimeMillis() - start);
            log.info("GET /v1/courses — returned {} courses in {}ms",
                    courses.size(), System.currentTimeMillis() - start);
            return ResponseEntity.ok(courses);

        } catch (Exception e) {
            metrics.timing("api.courses.list.duration", System.currentTimeMillis() - start);
            log.error("GET /v1/courses — error fetching courses: {}", e.getMessage(), e);
            throw e;
        }
    }

    // ── POST /v1/courses ──────────────────────────────────────────────────────
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseCreateRequest req) {

        long start = System.currentTimeMillis();
        metrics.count("api.courses.create.count");
        log.info("POST /v1/courses — creating course with name: {}", req.getTitle());

        try {
            CourseResponse resp = courseService.createCourse(req);
            URI location = URI.create("/v1/courses/" + resp.getId());
            metrics.timing("api.courses.create.duration", System.currentTimeMillis() - start);
            log.info("POST /v1/courses — course created with id: {} in {}ms",
                    resp.getId(), System.currentTimeMillis() - start);
            return ResponseEntity.created(location).body(resp);

        } catch (Exception e) {
            metrics.timing("api.courses.create.duration", System.currentTimeMillis() - start);
            log.error("POST /v1/courses — error creating course: {}", e.getMessage(), e);
            throw e;
        }
    }

    // ── GET /v1/courses/{id} ──────────────────────────────────────────────────
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CourseResponse> getCourse(@PathVariable String id) {

        long start = System.currentTimeMillis();
        metrics.count("api.courses.get.count");
        log.info("GET /v1/courses/{} — fetching course", id);

        try {
            CourseResponse resp = courseService.getCourse(id);
            metrics.timing("api.courses.get.duration", System.currentTimeMillis() - start);
            log.info("GET /v1/courses/{} — returned in {}ms", id, System.currentTimeMillis() - start);
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            metrics.timing("api.courses.get.duration", System.currentTimeMillis() - start);
            log.error("GET /v1/courses/{} — error: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    // ── PUT /v1/courses/{id} ──────────────────────────────────────────────────
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CourseResponse> updateCourse(@PathVariable String id,
                                                       @Valid @RequestBody CourseUpdateRequest req) {
        long start = System.currentTimeMillis();
        metrics.count("api.courses.update.count");
        log.info("PUT /v1/courses/{} — update requested", id);

        try {
            CourseResponse resp = courseService.updateCourse(id, req);
            metrics.timing("api.courses.update.duration", System.currentTimeMillis() - start);
            log.info("PUT /v1/courses/{} — updated in {}ms", id, System.currentTimeMillis() - start);
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            metrics.timing("api.courses.update.duration", System.currentTimeMillis() - start);
            log.error("PUT /v1/courses/{} — error: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    // ── DELETE /v1/courses/{id} ───────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable String id) {

        long start = System.currentTimeMillis();
        metrics.count("api.courses.delete.count");
        log.info("DELETE /v1/courses/{} — delete requested", id);

        try {
            courseService.deleteCourse(id);
            metrics.timing("api.courses.delete.duration", System.currentTimeMillis() - start);
            log.info("DELETE /v1/courses/{} — deleted in {}ms", id, System.currentTimeMillis() - start);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            metrics.timing("api.courses.delete.duration", System.currentTimeMillis() - start);
            log.error("DELETE /v1/courses/{} — error: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleUnsupported() {
        log.warn("Courses endpoint — unsupported Content-Type");
        return ResponseEntity.status(415).body(Map.of("message", "Content-Type must be application/json"));
    }
}