package com.skillgapfusion.model;

import java.util.List;
import java.util.Map;

public class DashboardData {
    private int readiness;
    private int criticalGaps;
    private List<Skill> prioritySkills;
    private List<Candidate> topCandidates;
    private Map<String, Integer> categoryReadiness;

    public DashboardData(int readiness, int criticalGaps, List<Skill> prioritySkills,
                         List<Candidate> topCandidates, Map<String, Integer> categoryReadiness) {
        this.readiness = readiness;
        this.criticalGaps = criticalGaps;
        this.prioritySkills = prioritySkills;
        this.topCandidates = topCandidates;
        this.categoryReadiness = categoryReadiness;
    }

    public int getReadiness() {
        return readiness;
    }

    public int getCriticalGaps() {
        return criticalGaps;
    }

    public List<Skill> getPrioritySkills() {
        return prioritySkills;
    }

    public List<Candidate> getTopCandidates() {
        return topCandidates;
    }

    public Map<String, Integer> getCategoryReadiness() {
        return categoryReadiness;
    }
}
