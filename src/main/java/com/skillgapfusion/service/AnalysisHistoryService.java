package com.skillgapfusion.service;

import com.skillgapfusion.model.AnalysisRecord;
import com.skillgapfusion.model.ScanResult;
import com.skillgapfusion.repository.AnalysisRecordRepository;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;

@Service
public class AnalysisHistoryService {
    private final AnalysisRecordRepository analysisRecordRepository;

    public AnalysisHistoryService(AnalysisRecordRepository analysisRecordRepository) {
        this.analysisRecordRepository = analysisRecordRepository;
    }

    public void save(Principal principal, String analysisType, String targetRole, ScanResult result) {
        if (principal == null || result == null) {
            return;
        }
        analysisRecordRepository.save(new AnalysisRecord(normalizeEmail(principal.getName()), analysisType, targetRole, result));
    }

    public List<AnalysisRecord> latestFor(Principal principal) {
        if (principal == null) {
            return List.of();
        }
        return analysisRecordRepository.findTop10ByUserEmailOrderByCreatedAtDesc(normalizeEmail(principal.getName()));
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
