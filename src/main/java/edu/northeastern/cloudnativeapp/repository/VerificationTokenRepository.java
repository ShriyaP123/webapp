package edu.northeastern.cloudnativeapp.repository;

import edu.northeastern.cloudnativeapp.entity.VerificationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationTokenEntity, Long> {

    // Find token by the UUID string
    Optional<VerificationTokenEntity> findByToken(String token);
}