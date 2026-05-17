package edu.northeastern.cloudnativeapp.service;

import edu.northeastern.cloudnativeapp.dto.SyllabusResponse;
import edu.northeastern.cloudnativeapp.entity.CourseEntity;
import edu.northeastern.cloudnativeapp.entity.SyllabusEntity;
import edu.northeastern.cloudnativeapp.repository.SyllabusRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.time.OffsetDateTime;

@Service
public class SyllabusService {

    private final SyllabusRepository syllabusRepo;
    private final S3Service s3Service;
    private final CourseService courseService;

    public SyllabusService(SyllabusRepository syllabusRepo, S3Service s3Service, CourseService courseService) {
        this.syllabusRepo = syllabusRepo;
        this.s3Service = s3Service;
        this.courseService = courseService;
    }

    public SyllabusResponse uploadSyllabus(String courseId, MultipartFile file) throws IOException {
        CourseEntity course = courseService.findCourseEntity(courseId); // 404 if not found

        if (Boolean.TRUE.equals(course.getHasSyllabus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Syllabus already exists for this course");
        }
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required and cannot be empty");
        }

        String key = s3Service.uploadFile(courseId, file);
        String url = s3Service.getFileUrl(key);

        SyllabusEntity syllabus = new SyllabusEntity();
        syllabus.setCourseId(courseId);
        syllabus.setFileName(file.getOriginalFilename());
        syllabus.setS3BucketName(s3Service.getBucketName());
        syllabus.setS3ObjectKey(key);
        syllabus.setContentType(file.getContentType());
        syllabus.setFileSize(file.getSize());
        syllabus.setUrl(url);
        syllabusRepo.save(syllabus);

        course.setHasSyllabus(true);
        course.setDateUpdated(OffsetDateTime.now());
        courseService.save(course);

        return SyllabusResponse.from(syllabus);
    }

    public SyllabusResponse getSyllabus(String courseId) {
        courseService.findCourseEntity(courseId); // ensures course exists
        SyllabusEntity s = syllabusRepo.findByCourseId(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No syllabus found for this course"));
        return SyllabusResponse.from(s);
    }

    public void deleteSyllabus(String courseId) {
        CourseEntity course = courseService.findCourseEntity(courseId);
        SyllabusEntity s = syllabusRepo.findByCourseId(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No syllabus found for this course"));

        s3Service.deleteFile(s.getS3ObjectKey());
        syllabusRepo.delete(s);

        course.setHasSyllabus(false);
        course.setDateUpdated(OffsetDateTime.now());
        courseService.save(course);
    }
}
