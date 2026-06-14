package com.skillgapfusion.controller;

import com.skillgapfusion.model.AppUser;
import com.skillgapfusion.service.AnalysisHistoryService;
import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.SkillService;
import com.skillgapfusion.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
//import java.util.List;

@Controller
public class ProfileController {
    private final UserService userService;
    private final AnalysisHistoryService analysisHistoryService;
    private final PageDataService pageDataService;
    private final SkillService skillService;

    public ProfileController(UserService userService, AnalysisHistoryService analysisHistoryService,
                             PageDataService pageDataService, SkillService skillService) {
        this.userService = userService;
        this.analysisHistoryService = analysisHistoryService;
        this.pageDataService = pageDataService;
        this.skillService = skillService;
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        pageDataService.addCommonData(model);
        AppUser profile = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Profile not found."));
        model.addAttribute("profile", profile);
        model.addAttribute("candidates", userService.candidatesFor(profile.getEmail()));
        model.addAttribute("history", analysisHistoryService.latestFor(principal));
        model.addAttribute("roles", skillService.roleNames());
        // Pass current selected role (may be null) and skills (empty if no role selected)
        model.addAttribute("role", skillService.selectedRole());
        model.addAttribute("skills", skillService.allSkills());
        return "profile";
    }

    @PostMapping("/profile/setup")
    public String setupCareer(@RequestParam String careerRole, Principal principal) {
        skillService.loadRole(careerRole);
        return "redirect:/resume";
    }
}
