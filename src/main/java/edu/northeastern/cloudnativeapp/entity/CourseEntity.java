package edu.northeastern.cloudnativeapp.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "courses",
        uniqueConstraints = @UniqueConstraint(columnNames = {"department_code", "number"}))
public class CourseEntity {

    @Id
    @Column(columnDefinition = "VARCHAR(36)")
    private String id;

    @Column(name = "department_code", nullable = false, length = 6)
    private String departmentCode;

    @Column(name = "number", nullable = false, length = 6)
    private String number;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "credit_hours", nullable = false)
    private Integer creditHours;

    @Column(nullable = false, length = 20)
    private String classification;

    @Column(length = 2000)
    private String description;

    @Column(length = 512)
    private String prerequisites;

    @Column(name = "has_syllabus", nullable = false)
    private Boolean hasSyllabus = false;

    @Column(name = "date_created", nullable = false)
    private OffsetDateTime dateCreated;

    @Column(name = "date_updated", nullable = false)
    private OffsetDateTime dateUpdated;

    @PrePersist
    public void prePersist() {
        if (id == null) id = UUID.randomUUID().toString();
        dateCreated = OffsetDateTime.now();
        dateUpdated = OffsetDateTime.now();
        hasSyllabus = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(Integer creditHours) {
        this.creditHours = creditHours;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrerequisites() {
        return prerequisites;
    }

    public void setPrerequisites(String prerequisites) {
        this.prerequisites = prerequisites;
    }

    public Boolean getHasSyllabus() {
        return hasSyllabus;
    }

    public void setHasSyllabus(Boolean hasSyllabus) {
        this.hasSyllabus = hasSyllabus;
    }

    public OffsetDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(OffsetDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    public OffsetDateTime getDateUpdated() {
        return dateUpdated;
    }

    public void setDateUpdated(OffsetDateTime dateUpdated) {
        this.dateUpdated = dateUpdated;
    }
}
