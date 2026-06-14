package com.skillgapfusion.controller;

import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.SkillService;
import com.skillgapfusion.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class DashboardController {
    private final SkillService skillService;
    private final UserService userService;
    private final PageDataService pageDataService;

    public DashboardController(SkillService skillService, UserService userService, PageDataService pageDataService) {
        this.skillService = skillService;
        this.userService = userService;
        this.pageDataService = pageDataService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        pageDataService.addCommonData(model);
        var resumeScan = skillService.lastResumeScan();
        var dashboard = skillService.dashboard(userService.candidatesFor(principal.getName()));

        model.addAttribute("dashboard", dashboard);
        model.addAttribute("resumeScan", resumeScan);

        // Resume score: blend of match% (70%) + readiness (30%)
        int readiness = skillService.readiness();
        int matchPct = resumeScan.getMatchPercent();
        int resumeScore = (matchPct * 70 + readiness * 30) / 100;
        model.addAttribute("resumeScore", resumeScore);

        // Resume status
        String resumeStatus;
        if (resumeScore >= 80) resumeStatus = "Excellent";
        else if (resumeScore >= 60) resumeStatus = "Good";
        else resumeStatus = "Needs Improvement";
        model.addAttribute("resumeStatus", resumeStatus);

        // Career readiness
        model.addAttribute("careerReadiness", readiness);

        // Suggestions
        var suggestions = buildSuggestions(resumeScan.getMissing(), resumeScore);
        model.addAttribute("suggestions", suggestions);

        // User info
        userService.findByEmail(principal.getName()).ifPresent(u -> {
            model.addAttribute("userName", u.getName());
            model.addAttribute("userEmail", u.getEmail());
        });

        return "dashboard";
    }

    private java.util.List<String> buildSuggestions(java.util.List<String> missingSkills, int score) {
        var list = new java.util.ArrayList<String>();
        missingSkills.stream().limit(3).forEach(s -> list.add("Learn " + s));
        if (score < 70) list.add("Improve Resume Formatting");
        if (score < 80) list.add("Add Certifications");
        list.add("Include GitHub Projects");
        list.add("Build Backend Projects");
        return list.stream().limit(6).toList();
    }
}
