package edu.northeastern.cloudnativeapp.repository;

import edu.northeastern.cloudnativeapp.entity.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<CourseEntity, String> {
    Optional<CourseEntity> findByDepartmentCodeAndNumber(String deptCode, String number);
    List<CourseEntity> findAllByOrderByDepartmentCodeAscNumberAsc();
}
