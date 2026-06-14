package com.skillgapfusion.controller;

import com.skillgapfusion.service.PageDataService;
import com.skillgapfusion.service.ReportService;
import com.skillgapfusion.service.SkillService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ExportController {
    private final SkillService skillService;
    private final ReportService reportService;
    private final PageDataService pageDataService;

    public ExportController(SkillService skillService, ReportService reportService, PageDataService pageDataService) {
        this.skillService = skillService;
        this.reportService = reportService;
        this.pageDataService = pageDataService;
    }

    @GetMapping("/export/report")
    public ResponseEntity<String> exportReport() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=skillgap-report.txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(pageDataService.reportText());
    }

    @GetMapping("/export/skills")
    public ResponseEntity<String> exportSkills() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=skillgap-skills.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(reportService.csv(skillService.allSkills()));
    }
}
