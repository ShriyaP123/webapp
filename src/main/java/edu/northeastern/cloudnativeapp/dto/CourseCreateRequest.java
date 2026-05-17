package edu.northeastern.cloudnativeapp.dto;


import jakarta.validation.constraints.*;

public class CourseCreateRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Z]{2,6}$", message = "department_code must be 2-6 uppercase letters")
    private String department_code;

    @NotBlank
    @Size(min = 1, max = 6)
    private String number;

    @NotBlank
    @Size(min = 1, max = 255)
    private String title;

    @NotNull
    @Min(1) @Max(8)
    private Integer credit_hours;

    @NotBlank
    @Pattern(regexp = "^(core|elective)$", message = "classification must be core or elective")
    private String classification;

    @Size(max = 2000)
    private String description;

    @Size(max = 512)
    private String prerequisites;

    public @NotBlank @Pattern(regexp = "^[A-Z]{2,6}$", message = "department_code must be 2-6 uppercase letters") String getDepartment_code() {
        return department_code;
    }

    public void setDepartment_code(@NotBlank @Pattern(regexp = "^[A-Z]{2,6}$", message = "department_code must be 2-6 uppercase letters") String department_code) {
        this.department_code = department_code;
    }

    public @NotBlank @Size(min = 1, max = 6) String getNumber() {
        return number;
    }

    public void setNumber(@NotBlank @Size(min = 1, max = 6) String number) {
        this.number = number;
    }

    public @NotBlank @Size(min = 1, max = 255) String getTitle() {
        return title;
    }

    public void setTitle(@NotBlank @Size(min = 1, max = 255) String title) {
        this.title = title;
    }

    public @NotNull @Min(1) @Max(8) Integer getCredit_hours() {
        return credit_hours;
    }

    public void setCredit_hours(@NotNull @Min(1) @Max(8) Integer credit_hours) {
        this.credit_hours = credit_hours;
    }

    public @NotBlank @Pattern(regexp = "^(core|elective)$", message = "classification must be core or elective") String getClassification() {
        return classification;
    }

    public void setClassification(@NotBlank @Pattern(regexp = "^(core|elective)$", message = "classification must be core or elective") String classification) {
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
}
