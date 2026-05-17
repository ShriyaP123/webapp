package edu.northeastern.cloudnativeapp.dto;


import edu.northeastern.cloudnativeapp.entity.CourseEntity;
import java.time.OffsetDateTime;

public class CourseResponse {
    private String id;
    private String department_code;
    private String number;
    private String title;
    private Integer credit_hours;
    private String classification;
    private String description;
    private String prerequisites;
    private Boolean has_syllabus;
    private OffsetDateTime date_created;
    private OffsetDateTime date_updated;

    public static CourseResponse from(CourseEntity c) {
        CourseResponse r = new CourseResponse();
        r.id = c.getId();
        r.department_code = c.getDepartmentCode();
        r.number = c.getNumber();
        r.title = c.getTitle();
        r.credit_hours = c.getCreditHours();
        r.classification = c.getClassification();
        r.description = c.getDescription();
        r.prerequisites = c.getPrerequisites();
        r.has_syllabus = c.getHasSyllabus();
        r.date_created = c.getDateCreated();
        r.date_updated = c.getDateUpdated();
        return r;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getCredit_hours() {
        return credit_hours;
    }

    public void setCredit_hours(Integer credit_hours) {
        this.credit_hours = credit_hours;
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

    public Boolean getHas_syllabus() {
        return has_syllabus;
    }

    public void setHas_syllabus(Boolean has_syllabus) {
        this.has_syllabus = has_syllabus;
    }

    public OffsetDateTime getDate_created() {
        return date_created;
    }

    public void setDate_created(OffsetDateTime date_created) {
        this.date_created = date_created;
    }

    public OffsetDateTime getDate_updated() {
        return date_updated;
    }

    public void setDate_updated(OffsetDateTime date_updated) {
        this.date_updated = date_updated;
    }
}
