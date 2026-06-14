package com.skillgapfusion.controller;

import com.skillgapfusion.service.AnalysisHistoryService;
import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.SkillService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class AnalyticsController {
    private final SkillService skillService;
    private final AnalysisHistoryService analysisHistoryService;
    private final PageDataService pageDataService;

    public AnalyticsController(SkillService skillService, AnalysisHistoryService analysisHistoryService,
                               PageDataService pageDataService) {
        this.skillService = skillService;
        this.analysisHistoryService = analysisHistoryService;
        this.pageDataService = pageDataService;
    }

    @GetMapping("/analytics")
    public String analytics(Model model, Principal principal) {
        pageDataService.addCommonData(model);
        model.addAttribute("categoryReadiness", skillService.categoryReadiness());
        model.addAttribute("report", pageDataService.reportText());
        model.addAttribute("history", analysisHistoryService.latestFor(principal));
        return "analytics";
    }
}
