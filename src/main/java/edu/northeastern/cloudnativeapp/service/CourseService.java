package edu.northeastern.cloudnativeapp.service;

import edu.northeastern.cloudnativeapp.dto.CourseCreateRequest;
import edu.northeastern.cloudnativeapp.dto.CourseResponse;
import edu.northeastern.cloudnativeapp.dto.CourseUpdateRequest;
import edu.northeastern.cloudnativeapp.entity.CourseEntity;
import edu.northeastern.cloudnativeapp.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepo;

    public CourseService(CourseRepository courseRepo) {
        this.courseRepo = courseRepo;
    }

    public List<CourseResponse> getAllCourses() {
        return courseRepo.findAllByOrderByDepartmentCodeAscNumberAsc()
                .stream().map(CourseResponse::from).collect(Collectors.toList());
    }

    public CourseResponse getCourse(String id) {
        CourseEntity c = courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        return CourseResponse.from(c);
    }

    public CourseResponse createCourse(CourseCreateRequest req) {
        // Check uniqueness
        if (courseRepo.findByDepartmentCodeAndNumber(req.getDepartment_code(), req.getNumber()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Course with this department_code and number already exists");
        }
        CourseEntity c = new CourseEntity();
        c.setDepartmentCode(req.getDepartment_code());
        c.setNumber(req.getNumber());
        c.setTitle(req.getTitle());
        c.setCreditHours(req.getCredit_hours());
        c.setClassification(req.getClassification());
        c.setDescription(req.getDescription());
        c.setPrerequisites(req.getPrerequisites());
        courseRepo.save(c);
        return CourseResponse.from(c);
    }

    public CourseResponse updateCourse(String id, CourseUpdateRequest req) {
        // Check immutable fields
        if (req.getId() != null || req.getDepartment_code() != null || req.getNumber() != null
                || req.getHas_syllabus() != null || req.getDate_created() != null || req.getDate_updated() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Immutable fields cannot be updated");
        }
        // At least one updatable field must be provided
        if (req.getTitle() == null && req.getCredit_hours() == null
                && req.getClassification() == null && req.getDescription() == null
                && req.getPrerequisites() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one updatable field must be provided");
        }
        CourseEntity c = courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        if (req.getTitle() != null) c.setTitle(req.getTitle());
        if (req.getCredit_hours() != null) c.setCreditHours(req.getCredit_hours());
        if (req.getClassification() != null) c.setClassification(req.getClassification());
        if (req.getDescription() != null) c.setDescription(req.getDescription());
        if (req.getPrerequisites() != null) c.setPrerequisites(req.getPrerequisites());
        c.setDateUpdated(OffsetDateTime.now());
        courseRepo.save(c);
        return CourseResponse.from(c);
    }

    public void deleteCourse(String id) {
        CourseEntity c = courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        if (Boolean.TRUE.equals(c.getHasSyllabus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Delete the syllabus before deleting the course");
        }
        courseRepo.delete(c);
    }

    public CourseEntity findCourseEntity(String id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    public void save(CourseEntity c) {
        courseRepo.save(c);
    }
}
