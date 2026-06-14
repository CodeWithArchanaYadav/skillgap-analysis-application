package com.skillgapfusion.repository;

import com.skillgapfusion.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, String> {
    List<Candidate> findByUserEmailOrderByScoreDesc(String userEmail);

    List<Candidate> findByUserEmailIsNull();
}
