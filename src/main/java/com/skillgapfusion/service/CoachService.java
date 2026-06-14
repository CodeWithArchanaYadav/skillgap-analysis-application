package com.skillgapfusion.service;

import com.skillgapfusion.model.Skill;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class CoachService {
    public String reply(String question, List<Skill> skills) {
        Skill topGap = skills.stream()
                .filter(skill -> skill.getGap() > 0)
                .max(Comparator.comparing(Skill::getGap))
                .orElse(null);
        if (topGap == null) {
            return "Your main skill gaps are closed. Focus on portfolio polish, mock interviews, and job-specific keywords.";
        }
        return "Focus first on " + topGap.getName()
                + ". Your gap is " + topGap.getGap()
                + " level(s). Make one small project, revise core concepts, and prepare one interview answer. Question received: "
                + clean(question);
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return "career guidance";
        }
        return value.length() > 120 ? value.substring(0, 120) : value;
    }
}
