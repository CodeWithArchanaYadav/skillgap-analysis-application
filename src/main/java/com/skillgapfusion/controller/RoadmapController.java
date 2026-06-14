package com.skillgapfusion.controller;

import com.skillgapfusion.service.CoachService;
import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.RoadmapService;
import com.skillgapfusion.service.SkillService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RoadmapController {
    private final SkillService skillService;
    private final RoadmapService roadmapService;
    private final CoachService coachService;
    private final PageDataService pageDataService;

    public RoadmapController(SkillService skillService, RoadmapService roadmapService,
                             CoachService coachService, PageDataService pageDataService) {
        this.skillService = skillService;
        this.roadmapService = roadmapService;
        this.coachService = coachService;
        this.pageDataService = pageDataService;
    }

    @GetMapping("/roadmap")
    public String roadmap(Model model) {
        addRoadmapPageData(model);
        return "roadmap";
    }

    @PostMapping("/coach")
    public String coach(@RequestParam String question, Model model) {
        addRoadmapPageData(model);
        model.addAttribute("answer", coachService.reply(question, skillService.allSkills()));
        return "roadmap";
    }

    private void addRoadmapPageData(Model model) {
        pageDataService.addCommonData(model);
        model.addAttribute("plan", roadmapService.learningPlan(skillService.allSkills()));
        model.addAttribute("projects", roadmapService.projectIdeas(skillService.allSkills(), skillService.selectedRole()));
        model.addAttribute("questions", roadmapService.interviewQuestions(skillService.allSkills()));
    }
}
