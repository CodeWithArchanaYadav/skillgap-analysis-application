package com.skillgapfusion.controller;

import com.skillgapfusion.model.ResumeJobMatchResult;
import com.skillgapfusion.model.ScanResult;
import com.skillgapfusion.service.AnalysisHistoryService;
import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.ResumeService;
import com.skillgapfusion.service.SkillService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
//import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Controller
public class ResumeController {
    private final SkillService skillService;
    private final ResumeService resumeService;
    private final AnalysisHistoryService analysisHistoryService;
    private final PageDataService pageDataService;

    public ResumeController(SkillService skillService, ResumeService resumeService,
                            AnalysisHistoryService analysisHistoryService, PageDataService pageDataService) {
        this.skillService = skillService;
        this.resumeService = resumeService;
        this.analysisHistoryService = analysisHistoryService;
        this.pageDataService = pageDataService;
    }

    @GetMapping("/resume")
    public String resume(Model model, Principal principal) {
        addResumePageData(model, principal);
        return "resume";
    }

    @PostMapping("/resume/scan")
    public String scanResume(@RequestParam String resumeText, Principal principal) {
        ScanResult result = skillService.scanText(resumeText, true);
        analysisHistoryService.save(principal, "Resume Text Scan", skillService.selectedRole(), result);
        return "redirect:/resume";
    }

    @PostMapping("/resume/upload")
    public String uploadResume(@RequestParam("resumeFile") MultipartFile resumeFile,
                               Model model, Principal principal) {
        try {
            String extractedText = resumeService.extractText(resumeFile);
            ScanResult result = skillService.scanText(extractedText, true);
            analysisHistoryService.save(principal, "Resume File Upload", skillService.selectedRole(), result);
            addResumePageData(model, principal);
            model.addAttribute("resumeScan", result);
            model.addAttribute("uploadMessage", "Resume uploaded and analyzed: " + resumeFile.getOriginalFilename());
            model.addAttribute("extractedText",
                    extractedText.length() > 1200 ? extractedText.substring(0, 1200) + "..." : extractedText);
            return "resume";
        } catch (IllegalArgumentException ex) {
            addResumePageData(model, principal);
            model.addAttribute("uploadError", ex.getMessage());
            return "resume";
        }
    }

    @PostMapping("/job/scan")
    public String scanJob(@RequestParam String jobText, Principal principal) {
        ScanResult result = skillService.scanText(jobText, false);
        analysisHistoryService.save(principal, "Job Description Scan", skillService.selectedRole(), result);
        return "redirect:/resume";
    }

    /**
     * Resume vs Job Description matching — compares extracted keywords from both texts.
     */
    @PostMapping("/resume/match")
    public String matchResumeVsJob(@RequestParam String resumeText,
                                   @RequestParam String jobDescText,
                                   @RequestParam(required = false, defaultValue = "Job Description") String jobTitle,
                                   Model model, Principal principal) {
        List<String> resumeKeywords = extractKeywords(resumeText);
        List<String> jobKeywords    = extractKeywords(jobDescText);

        List<String> matched = jobKeywords.stream()
                .filter(k -> resumeKeywords.stream().anyMatch(r -> r.equalsIgnoreCase(k)))
                .distinct().toList();
        List<String> missing = jobKeywords.stream()
                .filter(k -> matched.stream().noneMatch(m -> m.equalsIgnoreCase(k)))
                .distinct().toList();

        int matchPercent = jobKeywords.isEmpty() ? 0
                : Math.round((matched.size() * 100f) / jobKeywords.size());

        ResumeJobMatchResult matchResult = new ResumeJobMatchResult(
                matchPercent, matched, missing, jobTitle, jobDescText.length() > 300
                ? jobDescText.substring(0, 300) + "..." : jobDescText);

        ScanResult scanResult = new ScanResult(matched, missing, matchPercent);
        analysisHistoryService.save(principal, "Resume vs JD Match", jobTitle, scanResult);

        addResumePageData(model, principal);
        model.addAttribute("matchResult", matchResult);
        return "resume";
    }

    /** Simple keyword extractor: splits on whitespace/punctuation, filters words ≥3 chars. */
    private List<String> extractKeywords(String text) {
        if (text == null || text.isBlank()) return List.of();
        Pattern splitter = Pattern.compile("[\\s,;:.()\\[\\]{}|/\\\\\"'!?@#$%^&*+=<>]+");
        return splitter.splitAsStream(text)
                .map(w -> w.toLowerCase(Locale.ROOT))
                .filter(w -> w.length() >= 3)
                .distinct()
                .toList();
    }

    private void addResumePageData(Model model, Principal principal) {
        pageDataService.addCommonData(model);
        model.addAttribute("resumeScan", skillService.lastResumeScan());
        model.addAttribute("jobScan",    skillService.lastJobScan());
        model.addAttribute("history",    analysisHistoryService.latestFor(principal));
    }
}
