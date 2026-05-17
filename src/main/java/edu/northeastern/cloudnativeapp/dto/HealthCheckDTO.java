package edu.northeastern.cloudnativeapp.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public class HealthCheckDTO {
    @NotBlank private Long checkId;
    @NotBlank private Instant checkDatetime;

    public @NotBlank Long getCheckId() {
        return checkId;
    }

    public void setCheckId(@NotBlank Long checkId) {
        this.checkId = checkId;
    }

    public @NotBlank Instant getCheckDatetime() {
        return checkDatetime;
    }

    public void setCheckDatetime(@NotBlank Instant checkDatetime) {
        this.checkDatetime = checkDatetime;
    }
}
