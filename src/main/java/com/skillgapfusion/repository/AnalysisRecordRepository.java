package com.skillgapfusion.repository;

import com.skillgapfusion.model.AnalysisRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnalysisRecordRepository extends JpaRepository<AnalysisRecord, Long> {
    List<AnalysisRecord> findTop10ByUserEmailOrderByCreatedAtDesc(String userEmail);
}
