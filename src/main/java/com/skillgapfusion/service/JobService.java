package com.skillgapfusion.service;

import com.skillgapfusion.model.JobMatch;
import com.skillgapfusion.model.JobPosting;
import com.skillgapfusion.model.Skill;
import com.skillgapfusion.repository.JobPostingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobPostingRepository jobPostingRepository;

    public JobService(JobPostingRepository jobPostingRepository) {
        this.jobPostingRepository = jobPostingRepository;
        seedJobsIfEmpty();
    }

    /** Returns job-match results computed against the learner's strong skills. */
    public List<JobMatch> matches(List<Skill> learnerSkills) {
        Set<String> strongSkills = learnerSkills.stream()
                .filter(skill -> skill.getCurrentLevel() >= 3)
                .map(Skill::getName)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        return jobPostingRepository.findAll().stream()
                .map(job -> new JobMatch(job.getRole(), job.getCompany(), job.getRequiredSkills(),
                        match(job.getRequiredSkills(), strongSkills)))
                .toList();
    }

    private int match(List<String> requiredSkills, Set<String> strongSkills) {
        long hits = requiredSkills.stream().filter(s -> strongSkills.contains(s.toLowerCase())).count();
        return Math.round((hits * 100f) / requiredSkills.size());
    }

    private void seedJobsIfEmpty() {
        if (jobPostingRepository.count() > 0) return;
        List<JobPosting> jobs = List.of(
            new JobPosting("Java Full Stack Intern",      "NovaStack Systems",  List.of("Java","Spring Boot","MySQL","JavaScript","Authentication")),
            new JobPosting("Secure Web Developer",        "ShieldSoft Labs",    List.of("JavaScript","Cyber Security","Spring Boot","Authentication","MySQL")),
            new JobPosting("Database Application Trainee","DataNest",           List.of("MySQL","Database Design","Java","Excel")),
            new JobPosting("Frontend Developer",          "PixelForge",         List.of("HTML","CSS","JavaScript","React")),
            new JobPosting("Software Modelling Assistant","ModelWorks",         List.of("Software Modelling","Operating Systems","Java","Databases")),
            new JobPosting("Cybersecurity Trainee",       "SecureLayer",        List.of("Cyber Security","Operating Systems","Secure Coding","Networking Basics")),
            new JobPosting("Data Analyst Intern",         "MetricNest",         List.of("Excel","SQL","Data Cleaning","Statistics")),
            new JobPosting("MERN Stack Intern",           "WebNest",            List.of("React","MongoDB","REST APIs","Authentication")),
            new JobPosting("Software Tester Intern",      "QualityWorks",       List.of("Manual Testing","SQL","API Testing","Test Documentation")),
            new JobPosting("Cloud Engineer Intern",       "CloudBridge",        List.of("Cloud Fundamentals","Linux Administration","Networking Basics","Docker","Cloud Security")),
            new JobPosting("AI/ML Engineer Intern",       "ModelCraft AI",      List.of("Python","Machine Learning","Data Preprocessing","Model Evaluation","APIs for ML")),
            new JobPosting("DevOps Engineer Intern",      "PipelineWorks",      List.of("Linux Administration","Git/GitHub","CI/CD Pipelines","Docker","Cloud Deployment")),
            new JobPosting("Mobile App Developer Intern", "AppNest Studios",    List.of("Mobile UI Design","Flutter","REST API Integration","Local Storage","Authentication"))
        );
        jobPostingRepository.saveAll(jobs);
    }
}
