package com.skillgapfusion.model;

import java.util.List;

public class JobMatch {
    private String role;
    private String company;
    private List<String> requiredSkills;
    private int matchPercent;

    public JobMatch(String role, String company, List<String> requiredSkills, int matchPercent) {
        this.role = role;
        this.company = company;
        this.requiredSkills = requiredSkills;
        this.matchPercent = matchPercent;
    }

    public String getRole() {
        return role;
    }

    public String getCompany() {
        return company;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public int getMatchPercent() {
        return matchPercent;
    }
}
