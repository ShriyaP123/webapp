package edu.northeastern.cloudnativeapp.dto;

import java.time.Instant;

public class UserResponseDTO {

    private String id;
    private String username;
    private String first_name;
    private String last_name;
    private Instant account_created;
    private Instant account_updated;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public Instant getAccount_created() {
        return account_created;
    }

    public void setAccount_created(Instant account_created) {
        this.account_created = account_created;
    }

    public Instant getAccount_updated() {
        return account_updated;
    }

    public void setAccount_updated(Instant account_updated) {
        this.account_updated = account_updated;
    }
}
