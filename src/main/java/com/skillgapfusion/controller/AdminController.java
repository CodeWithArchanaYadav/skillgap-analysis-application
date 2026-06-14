package com.skillgapfusion.controller;

import com.skillgapfusion.model.AppUser;
import com.skillgapfusion.model.Candidate;
import com.skillgapfusion.service.SkillService;
import com.skillgapfusion.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final SkillService skillService;

    public AdminController(UserService userService, SkillService skillService) {
        this.userService = userService;
        this.skillService = skillService;
    }

    // ── Dashboard ──────────────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        List<AppUser> users = userService.allUsers();
        List<Candidate> candidates = userService.candidates();
        List<Candidate> topCandidates = candidates.stream()
                .sorted(Comparator.comparingInt(Candidate::getScore).reversed())
                .limit(10).toList();

        model.addAttribute("totalUsers", userService.totalUsers());
        model.addAttribute("totalCandidates", userService.totalCandidates());
        model.addAttribute("topCandidates", topCandidates);
        model.addAttribute("recentUsers", users.stream().limit(5).toList());
        return "admin/dashboard";
    }

    // ── Users ──────────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public String adminUsers(Model model) {
        model.addAttribute("users", userService.allUsers());
        model.addAttribute("roles", skillService.roleNames());
        return "admin/users";
    }

    @PostMapping("/users/add")
    public String addUser(@RequestParam String name,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam(defaultValue = "USER") String role,
                          RedirectAttributes ra) {
        try {
            userService.adminAddUser(name, email, password, role);
            ra.addFlashAttribute("success", "User '" + name + "' added successfully.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete")
    public String deleteUser(@RequestParam String email, RedirectAttributes ra) {
        userService.deleteUser(email);
        ra.addFlashAttribute("success", "User deleted successfully.");
        return "redirect:/admin/users";
    }

    // ── Top Candidates ─────────────────────────────────────────────────────────
    @GetMapping("/candidates")
    public String adminCandidates(Model model) {
        List<Candidate> candidates = userService.candidates()
                .stream().sorted(Comparator.comparingInt(Candidate::getScore).reversed()).toList();
        model.addAttribute("candidates", candidates);
        return "admin/candidates";
    }

    // ── Analytics ─────────────────────────────────────────────────────────────
    @GetMapping("/analytics")
    public String adminAnalytics(Model model) {
        List<Candidate> candidates = userService.candidates();
        long total      = candidates.size();
        long excellent  = candidates.stream().filter(c -> c.getScore() >= 80).count();
        long good       = candidates.stream().filter(c -> c.getScore() >= 60 && c.getScore() < 80).count();
        long needsWork  = candidates.stream().filter(c -> c.getScore() < 60).count();

        model.addAttribute("totalCandidates", total);
        model.addAttribute("excellentCount",  excellent);
        model.addAttribute("goodCount",       good);
        model.addAttribute("needsWorkCount",  needsWork);
        model.addAttribute("totalUsers",      userService.totalUsers());
        model.addAttribute("candidates",      candidates);
        return "admin/analytics";
    }
}
