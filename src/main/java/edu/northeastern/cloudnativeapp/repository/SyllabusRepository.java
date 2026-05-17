package edu.northeastern.cloudnativeapp.repository;

import edu.northeastern.cloudnativeapp.entity.SyllabusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SyllabusRepository extends JpaRepository<SyllabusEntity, String> {
    Optional<SyllabusEntity> findByCourseId(String courseId);
}
