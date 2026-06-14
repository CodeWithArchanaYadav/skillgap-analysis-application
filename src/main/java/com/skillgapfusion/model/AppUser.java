package com.skillgapfusion.model;

import jakarta.persistence.*;

@Entity
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    // Stored as plain text per requirements
    private String passwordHash;

    private String role = "USER"; // USER or ADMIN

    public AppUser() {}

    public AppUser(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.passwordHash = password;
        this.role = "USER";
    }

    public AppUser(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.passwordHash = password;
        this.role = role;
    }

    @PrePersist
    public void ensureDefaults() {
        if (role == null) role = "USER";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role == null ? "USER" : role; }
    public void setRole(String role) { this.role = role; }
    // Alias for templates that still reference profileId
    public Long getProfileId() { return id; }
}
