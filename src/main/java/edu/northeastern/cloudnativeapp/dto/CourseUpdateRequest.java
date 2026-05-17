package edu.northeastern.cloudnativeapp.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

public class CourseUpdateRequest {

    @Size(min = 1, max = 255)
    private String title;

    @Min(1) @Max(8)
    private Integer credit_hours;

    @Pattern(regexp = "^(core|elective)$")
    private String classification;

    @Size(max = 2000)
    private String description;

    @Size(max = 512)
    private String prerequisites;

    // Immutable fields — presence triggers 400
    private String id;
    private String department_code;
    private String number;
    private Boolean has_syllabus;
    private String date_created;
    private String date_updated;

    public @Size(min = 1, max = 255) String getTitle() {
        return title;
    }

    public void setTitle(@Size(min = 1, max = 255) String title) {
        this.title = title;
    }

    public @Min(1) @Max(8) Integer getCredit_hours() {
        return credit_hours;
    }

    public void setCredit_hours(@Min(1) @Max(8) Integer credit_hours) {
        this.credit_hours = credit_hours;
    }

    public @Pattern(regexp = "^(core|elective)$") String getClassification() {
        return classification;
    }

    public void setClassification(@Pattern(regexp = "^(core|elective)$") String classification) {
        this.classification = classification;
    }

    public @Size(max = 2000) String getDescription() {
        return description;
    }

    public void setDescription(@Size(max = 2000) String description) {
        this.description = description;
    }

    public @Size(max = 512) String getPrerequisites() {
        return prerequisites;
    }

    public void setPrerequisites(@Size(max = 512) String prerequisites) {
        this.prerequisites = prerequisites;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDepartment_code() {
        return department_code;
    }

    public void setDepartment_code(String department_code) {
        this.department_code = department_code;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Boolean getHas_syllabus() {
        return has_syllabus;
    }

    public void setHas_syllabus(Boolean has_syllabus) {
        this.has_syllabus = has_syllabus;
    }

    public String getDate_created() {
        return date_created;
    }

    public void setDate_created(String date_created) {
        this.date_created = date_created;
    }

    public String getDate_updated() {
        return date_updated;
    }

    public void setDate_updated(String date_updated) {
        this.date_updated = date_updated;
    }
}
