package com.skillgapfusion.controller;

import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.SkillService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SkillController {
    private final SkillService skillService;
    private final PageDataService pageDataService;

    public SkillController(SkillService skillService, PageDataService pageDataService) {
        this.skillService = skillService;
        this.pageDataService = pageDataService;
    }

    @GetMapping("/skills")
    public String skills(Model model) {
        pageDataService.addCommonData(model);
        return "skills";
    }

    @PostMapping("/skills/role")
    public String changeRole(@RequestParam String role) {
        skillService.loadRole(role);
        return "redirect:/skills";
    }

    @PostMapping("/skills/add")
    public String addSkill(@RequestParam String name, @RequestParam String category,
                           @RequestParam int currentLevel, @RequestParam int requiredLevel) {
        skillService.addSkill(name, category, currentLevel, requiredLevel);
        return "redirect:/skills";
    }

    @PostMapping("/skills/update")
    public String updateSkill(@RequestParam int index, @RequestParam int currentLevel, @RequestParam int requiredLevel) {
        skillService.updateSkill(index, currentLevel, requiredLevel);
        return "redirect:/skills";
    }

    @PostMapping("/skills/delete/{index}")
    public String deleteSkill(@PathVariable int index) {
        skillService.removeSkill(index);
        return "redirect:/skills";
    }
}
