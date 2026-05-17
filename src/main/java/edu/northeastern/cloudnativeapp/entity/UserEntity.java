package edu.northeastern.cloudnativeapp.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    private String id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false)
    private boolean verified = false;

    @Column(name = "account_created", nullable = false, updatable = false)
    private Instant accountCreated;

    @Column(name = "account_updated", nullable = false)
    private Instant accountUpdated;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public Instant getAccountCreated() {
        return accountCreated;
    }

    public void setAccountCreated(Instant accountCreated) {
        this.accountCreated = accountCreated;
    }

    public Instant getAccountUpdated() {
        return accountUpdated;
    }

    public void setAccountUpdated(Instant accountUpdated) {
        this.accountUpdated = accountUpdated;
    }
}
