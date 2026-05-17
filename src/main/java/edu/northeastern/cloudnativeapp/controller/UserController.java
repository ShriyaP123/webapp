package edu.northeastern.cloudnativeapp.controller;

import edu.northeastern.cloudnativeapp.dto.*;
import edu.northeastern.cloudnativeapp.entity.UserEntity;
import edu.northeastern.cloudnativeapp.service.MetricsService;
import edu.northeastern.cloudnativeapp.service.UserService;
import edu.northeastern.cloudnativeapp.service.VerifyResult;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/v1/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final MetricsService metrics;

    public UserController(UserService userService, MetricsService metrics) {
        this.userService = userService;
        this.metrics = metrics;
    }

    // ── POST /v1/user/ — create account ──────────────────────────────────────
    @PostMapping("/")
    public ResponseEntity<UserResponseDTO> createUser(
            @Valid @RequestBody CreateUserRequestDTO dto) {

        long start = System.currentTimeMillis();
        metrics.count("api.user.create.count");
        log.info("POST /v1/user/ — account creation requested for email: {}", dto.getUsername());

        try {
            UserEntity user = userService.createUser(dto);

            if (user == null) {
                log.warn("POST /v1/user/ — account already exists for email: {}", dto.getUsername());
                metrics.timing("api.user.create.duration", System.currentTimeMillis() - start);
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

            metrics.timing("api.user.create.duration", System.currentTimeMillis() - start);
            log.info("POST /v1/user/ — account created successfully for email: {} in {}ms",
                    dto.getUsername(), System.currentTimeMillis() - start);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponseDTO(user));

        } catch (Exception e) {
            metrics.timing("api.user.create.duration", System.currentTimeMillis() - start);
            log.error("POST /v1/user/ — unexpected error creating account for email: {}: {}",
                    dto.getUsername(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ── GET /v1/user/self — get own profile ───────────────────────────────────
    @GetMapping("/self")
    public ResponseEntity<UserResponseDTO> getSelf(Authentication authentication) {

        long start = System.currentTimeMillis();
        metrics.count("api.user.self.get.count");
        log.info("GET /v1/user/self — request from: {}", authentication.getName());

        try {
            UserEntity user = userService.getUserByEmail(authentication.getName());
            metrics.timing("api.user.self.get.duration", System.currentTimeMillis() - start);
            log.info("GET /v1/user/self — profile returned for: {} in {}ms",
                    authentication.getName(), System.currentTimeMillis() - start);
            return ResponseEntity.ok(toResponseDTO(user));

        } catch (Exception e) {
            metrics.timing("api.user.self.get.duration", System.currentTimeMillis() - start);
            log.error("GET /v1/user/self — error retrieving profile for: {}: {}",
                    authentication.getName(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ── PUT /v1/user/self — update own profile ────────────────────────────────
    @PutMapping("/self")
    public ResponseEntity<Void> updateSelf(
            Authentication authentication,
            @RequestBody Map<String, Object> updates) {

        long start = System.currentTimeMillis();
        metrics.count("api.user.self.update.count");
        log.info("PUT /v1/user/self — update request from: {} with fields: {}",
                authentication.getName(), updates.keySet());

        Set<String> allowedFields = Set.of("first_name", "last_name", "password");

        for (String key : updates.keySet()) {
            if (!allowedFields.contains(key)) {
                log.warn("PUT /v1/user/self — rejected invalid field '{}' from: {}",
                        key, authentication.getName());
                metrics.timing("api.user.self.update.duration", System.currentTimeMillis() - start);
                return ResponseEntity.badRequest().build();
            }
        }

        try {
            UserEntity user = userService.getUserByEmail(authentication.getName());
            userService.updateUserFromMap(user, updates);
            metrics.timing("api.user.self.update.duration", System.currentTimeMillis() - start);
            log.info("PUT /v1/user/self — profile updated for: {} in {}ms",
                    authentication.getName(), System.currentTimeMillis() - start);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            metrics.timing("api.user.self.update.duration", System.currentTimeMillis() - start);
            log.error("PUT /v1/user/self — error updating profile for: {}: {}",
                    authentication.getName(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ── GET /v1/user/verify?email=xxx&token=xxx — verify email ───────────────
    // UPDATED: now accepts both email and token params to match the
    // link format sent by Lambda:
    // http://URL/v1/user/verify?email=someone@example.com&token=<UUID>
    // Replace your existing verifyEmail method with this

    @GetMapping("/verify")
    public ResponseEntity<Map<String, String>> verifyEmail(
            @RequestParam String email,
            @RequestParam String token) {

        long start = System.currentTimeMillis();
        metrics.count("api.user.verify.count");
        log.info("GET /v1/user/verify — email: {} token: {}", email, token);

        try {
            VerifyResult result = userService.verifyToken(email, token);
            metrics.timing("api.user.verify.duration", System.currentTimeMillis() - start);

            switch (result) {
                case SUCCESS:
                    log.info("GET /v1/user/verify — SUCCESS for: {}", email);
                    return ResponseEntity.ok().build();

                case TOKEN_NOT_FOUND:
                    log.warn("GET /v1/user/verify — token not found for: {}", email);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("message", "Invalid token"));

                case WRONG_EMAIL:
                    log.warn("GET /v1/user/verify — token does not belong to: {}", email);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("message", "Token does not belong to this email"));

                case ALREADY_USED:
                    log.warn("GET /v1/user/verify — token already used for: {}", email);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("message", "Token has already been used"));

                case EXPIRED:
                    log.warn("GET /v1/user/verify — token expired for: {}", email);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("message", "Token has expired. Please register again."));

                default:
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

        } catch (Exception e) {
            metrics.timing("api.user.verify.duration", System.currentTimeMillis() - start);
            log.error("GET /v1/user/verify — error for {}: {}", email, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }

    private UserResponseDTO toResponseDTO(UserEntity user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getEmail());
        dto.setFirst_name(user.getFirstName());
        dto.setLast_name(user.getLastName());
        dto.setAccount_created(user.getAccountCreated());
        dto.setAccount_updated(user.getAccountUpdated());
        return dto;
    }
}