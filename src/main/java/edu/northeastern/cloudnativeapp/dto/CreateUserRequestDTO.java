package edu.northeastern.cloudnativeapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class CreateUserRequestDTO {

    @Email
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotBlank
    private String first_name;

    @NotBlank
    private String last_name;

    public @Email @NotBlank String getUsername() {
        return username;
    }

    public void setUsername(@Email @NotBlank String username) {
        this.username = username;
    }

    public @NotBlank String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank String password) {
        this.password = password;
    }

    public @NotBlank String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(@NotBlank String first_name) {
        this.first_name = first_name;
    }

    public @NotBlank String getLast_name() {
        return last_name;
    }

    public void setLast_name(@NotBlank String last_name) {
        this.last_name = last_name;
    }
}
