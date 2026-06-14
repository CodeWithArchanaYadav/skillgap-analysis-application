package com.skillgapfusion.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class AnalysisRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userEmail;
    private String analysisType;
    private String targetRole;
    private int matchPercent;
    private LocalDateTime createdAt = LocalDateTime.now();
    @ElementCollection
    private List<String> foundSkills = new ArrayList<>();
    @ElementCollection
    private List<String> missingSkills = new ArrayList<>();

    public AnalysisRecord() {
    }

    public AnalysisRecord(String userEmail, String analysisType, String targetRole, ScanResult result) {
        this.userEmail = userEmail;
        this.analysisType = analysisType;
        this.targetRole = targetRole;
        this.matchPercent = result.getMatchPercent();
        this.foundSkills = new ArrayList<>(result.getFound());
        this.missingSkills = new ArrayList<>(result.getMissing());
    }

    public Long getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getAnalysisType() {
        return analysisType;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public int getMatchPercent() {
        return matchPercent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<String> getFoundSkills() {
        return foundSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }
}
