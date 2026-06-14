package com.skillgapfusion.controller;

import com.skillgapfusion.service.JobService;
import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.SkillService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class JobController {
    private final SkillService skillService;
    private final JobService jobService;
    private final PageDataService pageDataService;

    public JobController(SkillService skillService, JobService jobService, PageDataService pageDataService) {
        this.skillService = skillService;
        this.jobService = jobService;
        this.pageDataService = pageDataService;
    }

    @GetMapping("/jobs")
    public String jobs(Model model) {
        pageDataService.addCommonData(model);
        model.addAttribute("jobs", jobService.matches(skillService.allSkills()));
        return "jobs";
    }
}
