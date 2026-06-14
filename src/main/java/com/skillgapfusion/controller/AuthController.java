package com.skillgapfusion.controller;

import com.skillgapfusion.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/signup")
    public String signup() { return "signup"; }

    @PostMapping("/signup")
    public String register(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam(required = false) String confirmPassword,
                           Model model) {
        try {
            if (confirmPassword != null && !confirmPassword.isBlank() && !password.equals(confirmPassword)) {
                model.addAttribute("error", "Passwords do not match.");
                return "signup";
            }
            if (name == null || name.isBlank()) {
                model.addAttribute("error", "Name is required.");
                return "signup";
            }
            if (password == null || password.isBlank()) {
                model.addAttribute("error", "Password is required.");
                return "signup";
            }
            userService.register(name, email, password);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "signup";
        }
    }
}
