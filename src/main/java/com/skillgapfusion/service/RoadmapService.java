package com.skillgapfusion.service;

import com.skillgapfusion.model.Skill;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoadmapService {
    public List<String> learningPlan(List<Skill> skills) {
        return skills.stream()
                .filter(skill -> skill.getGap() > 0)
                .sorted((left, right) -> Integer.compare(right.getGap(), left.getGap()))
                .limit(8)
                .map(skill -> skill.getName() + ": " + advice(skill))
                .toList();
    }

    public List<String> projectIdeas(List<Skill> skills, String role) {
        String safeRole = (role == null || role.isBlank()) ? "your target role" : role;
        return skills.stream()
                .filter(skill -> skill.getGap() > 0)
                .limit(6)
                .map(skill -> "Build a " + skill.getName() + " mini project for a " + safeRole + " portfolio.")
                .toList();
    }

    public List<String> interviewQuestions(List<Skill> skills) {
        return skills.stream()
                .sorted((left, right) -> Integer.compare(right.getGap(), left.getGap()))
                .limit(10)
                .map(skill -> "How have you used " + skill.getName() + " in a real project, and what problem did it solve?")
                .toList();
    }

    private String advice(Skill skill) {
        if (skill.getGap() >= 3) {
            return "start from basics, complete guided practice, then make one small project.";
        }
        if (skill.getGap() == 2) {
            return "practice focused tasks and add proof to your resume.";
        }
        return "revise concepts and prepare one interview story.";
    }
}
