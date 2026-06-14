package com.skillgapfusion.service;

import com.skillgapfusion.model.ScanResult;
import com.skillgapfusion.model.Skill;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {
    public String textReport(String role, int readiness, ScanResult resumeScan, ScanResult jobScan, List<Skill> prioritySkills) {
        String plan = prioritySkills.stream()
                .filter(skill -> skill.getGap() > 0)
                .map(skill -> "- " + skill.getName() + " | current " + skill.getCurrentLevel() + " / required " + skill.getRequiredLevel())
                .collect(Collectors.joining("\n"));
        return "SkillGap Report\n"
                + "Role: " + role + "\n"
                + "Readiness: " + readiness + "%\n"
                + "Resume Match: " + resumeScan.getMatchPercent() + "%\n"
                + "Job Match: " + jobScan.getMatchPercent() + "%\n\n"
                + "Priority Skills\n"
                + (plan.isBlank() ? "No critical gaps." : plan);
    }

    public String csv(List<Skill> skills) {
        String rows = skills.stream()
                .map(skill -> csv(skill.getName()) + "," + csv(skill.getCategory()) + "," + skill.getCurrentLevel() + "," + skill.getRequiredLevel())
                .collect(Collectors.joining("\n"));
        return "Skill,Category,Current,Required\n" + rows;
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
