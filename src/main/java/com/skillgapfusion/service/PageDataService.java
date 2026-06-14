package com.skillgapfusion.service;

import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
public class PageDataService {
    private final SkillService skillService;
    private final ReportService reportService;

    public PageDataService(SkillService skillService, ReportService reportService) {
        this.skillService = skillService;
        this.reportService = reportService;
    }

    public void addCommonData(Model model) {
        model.addAttribute("role", skillService.selectedRole());
        model.addAttribute("roles", skillService.roleNames());
        model.addAttribute("skills", skillService.allSkills());
        model.addAttribute("readiness", skillService.readiness());
        model.addAttribute("resumeMatch", skillService.lastResumeScan().getMatchPercent());
        model.addAttribute("jobMatch", skillService.lastJobScan().getMatchPercent());
    }

    public String reportText() {
        return reportService.textReport(
                skillService.selectedRole(),
                skillService.readiness(),
                skillService.lastResumeScan(),
                skillService.lastJobScan(),
                skillService.prioritySkills());
    }
}
