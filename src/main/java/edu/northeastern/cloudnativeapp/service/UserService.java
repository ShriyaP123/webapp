package edu.northeastern.cloudnativeapp.service;

import edu.northeastern.cloudnativeapp.dto.CreateUserRequestDTO;
import edu.northeastern.cloudnativeapp.dto.UpdateUserRequestDTO;
import edu.northeastern.cloudnativeapp.entity.UserEntity;
import edu.northeastern.cloudnativeapp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import edu.northeastern.cloudnativeapp.entity.VerificationTokenEntity;
import edu.northeastern.cloudnativeapp.repository.VerificationTokenRepository;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SnsService snsService;
    private final VerificationTokenRepository tokenRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       SnsService snsService,
                       VerificationTokenRepository tokenRepository) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.snsService      = snsService;
        this.tokenRepository = tokenRepository;
    }

    // ── CREATE USER ───────────────────────────────────────────────────────────
    public UserEntity createUser(CreateUserRequestDTO dto) {

        // Duplicate check
        if (userRepository.findByEmail(dto.getUsername()).isPresent()) {
            return null;
        }

        Instant now = Instant.now();

        // Build and save user
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID().toString());
        user.setEmail(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setFirstName(dto.getFirst_name());
        user.setLastName(dto.getLast_name());
        user.setAccountCreated(now);
        user.setAccountUpdated(now);

        UserEntity saved = userRepository.save(user);
        log.info("User created and saved to DB: {}", saved.getEmail());

        // ── NEW: Generate token, save to DB with 2 min expiry, send email ──
        String token = UUID.randomUUID().toString();

        VerificationTokenEntity verificationToken = new VerificationTokenEntity();
        verificationToken.setToken(token);
        verificationToken.setEmail(saved.getEmail());
        verificationToken.setExpiresAt(Instant.now().plusSeconds(120)); // 2 minutes
        verificationToken.setUsed(false);
        tokenRepository.save(verificationToken);

        log.info("Verification token saved for: {} expires at: {}",
                saved.getEmail(), verificationToken.getExpiresAt());

        // Publish to SNS — Lambda will send the email
        snsService.publishUserCreated(saved.getEmail(), token);

        return saved;
    }

    // ── GET SELF ──────────────────────────────────────────────────────────────
    public UserEntity getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ── UPDATE SELF ───────────────────────────────────────────────────────────
    public void updateUser(UserEntity user, UpdateUserRequestDTO dto) {
        if (dto.getFirst_name() != null) {
            user.setFirstName(dto.getFirst_name());
        }
        if (dto.getLast_name() != null) {
            user.setLastName(dto.getLast_name());
        }
        if (dto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        user.setAccountUpdated(Instant.now());
        userRepository.save(user);
    }

    public void updateUserFromMap(UserEntity user, Map<String, Object> updates) {
        if (updates.containsKey("first_name")) {
            user.setFirstName((String) updates.get("first_name"));
        }
        if (updates.containsKey("last_name")) {
            user.setLastName((String) updates.get("last_name"));
        }
        if (updates.containsKey("password")) {
            user.setPassword(passwordEncoder.encode((String) updates.get("password")));
        }
        user.setAccountUpdated(Instant.now());
        userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.emptyList()
        );
    }

    // Replace your existing verifyToken method with this

    public VerifyResult verifyToken(String email, String token) {

        log.info("verifyToken called — email: {} token: {}", email, token);

        Optional<VerificationTokenEntity> optional = tokenRepository.findByToken(token);

        // ── Check 1: token exists ─────────────────────────────────────────────
        if (optional.isEmpty()) {
            log.warn("verifyToken — TOKEN_NOT_FOUND: {}", token);
            return VerifyResult.TOKEN_NOT_FOUND;
        }

        VerificationTokenEntity verificationToken = optional.get();
        log.info("verifyToken — found token for email: {} expires: {} used: {}",
                verificationToken.getEmail(),
                verificationToken.getExpiresAt(),
                verificationToken.isUsed());

        // ── Check 2: token belongs to this email ──────────────────────────────
        if (!verificationToken.getEmail().equals(email)) {
            log.warn("verifyToken — WRONG_EMAIL: token belongs to {} not {}",
                    verificationToken.getEmail(), email);
            return VerifyResult.WRONG_EMAIL;
        }

        // ── Check 3: token not already used ───────────────────────────────────
        if (verificationToken.isUsed()) {
            log.warn("verifyToken — ALREADY_USED for email: {}", email);
            return VerifyResult.ALREADY_USED;
        }

        // ── Check 4: token not expired ────────────────────────────────────────
        if (Instant.now().isAfter(verificationToken.getExpiresAt())) {
            log.warn("verifyToken — EXPIRED for email: {} expiredAt: {}  now: {}",
                    email, verificationToken.getExpiresAt(), Instant.now());
            return VerifyResult.EXPIRED;
        }

        // ── All checks passed — mark token used and user verified ─────────────
        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        user.setVerified(true);
        userRepository.save(user);

        log.info("verifyToken — SUCCESS for email: {}", email);
        return VerifyResult.SUCCESS;
    }
}