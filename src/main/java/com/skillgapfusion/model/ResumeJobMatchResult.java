package com.skillgapfusion.model;

import java.util.List;

public class ResumeJobMatchResult {
    private int matchPercent;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private String jobTitle;
    private String jobDescription;

    public ResumeJobMatchResult(int matchPercent, List<String> matchedSkills,
                                List<String> missingSkills, String jobTitle, String jobDescription) {
        this.matchPercent = matchPercent;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
    }

    public int getMatchPercent() { return matchPercent; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
    public String getJobTitle() { return jobTitle; }
    public String getJobDescription() { return jobDescription; }
}
