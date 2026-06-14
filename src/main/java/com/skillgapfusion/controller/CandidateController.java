package com.skillgapfusion.controller;

import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.SkillService;
import com.skillgapfusion.service.UserService;
import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Arrays;

@Controller
public class CandidateController {
    private final UserService userService;
    private final SkillService skillService;
   // private final PageDataService pageDataService;

    public CandidateController(UserService userService, SkillService skillService, PageDataService pageDataService) {
        this.userService = userService;
        this.skillService = skillService;
        //this.pageDataService = pageDataService;
    }

    /** Regular users no longer have a /users page — redirect to dashboard */
    @GetMapping("/users")
    public String users() {
        return "redirect:/dashboard";
    }

    @PostMapping("/users/add")
    public String addCandidate(@RequestParam String name, @RequestParam String skillsText, Principal principal) {
        userService.addCandidate(principal.getName(), name, skillService.selectedRole(), skillsText,
                skillService.scoreCandidate(Arrays.asList(skillsText.split(","))));
        return "redirect:/dashboard";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteCandidate(@PathVariable String id, Principal principal) {
        userService.deleteCandidate(id, principal.getName());
        return "redirect:/dashboard";
    }
}
