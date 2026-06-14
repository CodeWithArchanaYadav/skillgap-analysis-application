package com.skillgapfusion.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class Candidate {
    @Id
    private String id = UUID.randomUUID().toString();
    private String userEmail;
    private String name;
    private String targetRole;
    @ElementCollection
    private List<String> skills = new ArrayList<>();
    private int score;

    public Candidate() {
    }

    public Candidate(String name, String targetRole, List<String> skills, int score) {
        this.name = name;
        this.targetRole = targetRole;
        this.skills = skills;
        this.score = score;
    }

    public Candidate(String userEmail, String name, String targetRole, List<String> skills, int score) {
        this.userEmail = userEmail;
        this.name = name;
        this.targetRole = targetRole;
        this.skills = skills;
        this.score = score;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
