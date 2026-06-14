package com.skillgapfusion.service;

import com.skillgapfusion.model.AppUser;
import com.skillgapfusion.model.Candidate;
import com.skillgapfusion.repository.CandidateRepository;
import com.skillgapfusion.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CandidateRepository candidateRepository;

    private static final String DEMO_EMAIL  = "demo@skillgap.local";
    private static final String ADMIN_EMAIL = "admin@skillgap.local";

    private static final Logger log = org.slf4j.LoggerFactory.getLogger(UserService.class);

    public UserService(UserRepository userRepository, CandidateRepository candidateRepository) {
        this.userRepository = userRepository;
        this.candidateRepository = candidateRepository;
    }

    @PostConstruct
    public void init() {
        try {
            seedData();
        } catch (Exception ex) {
            log.warn("Could not seed initial data (DB may not be ready): {}", ex.getMessage());
        }
    }

    public Optional<AppUser> findByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email));
    }

    // ── Registration (users self-register) ────────────────────────────────────
    public void register(String name, String email, String password) {
        String cleanEmail = normalizeEmail(email);
        String cleanName  = name == null ? "" : name.trim();
        if (cleanName.isBlank())                          throw new IllegalArgumentException("Name is required.");
        if (userRepository.existsByEmail(cleanEmail))     throw new IllegalArgumentException("Email already registered.");
        if (password == null || password.isBlank())       throw new IllegalArgumentException("Password is required.");
        userRepository.save(new AppUser(cleanName, cleanEmail, password, "USER"));
    }

    // ── Admin: add any user (with role) ───────────────────────────────────────
    public void adminAddUser(String name, String email, String password, String role) {
        String cleanEmail = normalizeEmail(email);
        String cleanName  = name == null ? "" : name.trim();
        if (cleanName.isBlank())                          throw new IllegalArgumentException("Name is required.");
        if (userRepository.existsByEmail(cleanEmail))     throw new IllegalArgumentException("Email already registered.");
        if (password == null || password.isBlank())       throw new IllegalArgumentException("Password is required.");
        String cleanRole = (role != null && role.equalsIgnoreCase("ADMIN")) ? "ADMIN" : "USER";
        userRepository.save(new AppUser(cleanName, cleanEmail, password, cleanRole));
    }

    // ── Queries ────────────────────────────────────────────────────────────────
    public List<AppUser> allUsers() {
        return userRepository.findAll().stream()
                .filter(u -> !"ADMIN".equals(u.getRole()))
                .toList();
    }

    public List<AppUser> allUsersIncludingAdmins() {
        return userRepository.findAll();
    }

    public List<Candidate> candidates() { return candidateRepository.findAll(); }

    public List<Candidate> candidatesFor(String email) {
        return candidateRepository.findByUserEmailOrderByScoreDesc(normalizeEmail(email));
    }

    // ── Candidate management ───────────────────────────────────────────────────
    public void addCandidate(String email, String name, String role, String skillsText, int score) {
        List<String> skills = Arrays.stream(skillsText.split(","))
                .map(String::trim).filter(v -> !v.isBlank()).toList();
        candidateRepository.save(new Candidate(normalizeEmail(email), name, role, skills, score));
    }

    public void deleteCandidate(String id) { candidateRepository.deleteById(id); }

    public void deleteCandidate(String id, String email) {
        String cleanEmail = normalizeEmail(email);
        candidateRepository.findById(id)
                .filter(c -> cleanEmail.equals(c.getUserEmail()))
                .ifPresent(candidateRepository::delete);
    }

    // ── Admin: delete user ─────────────────────────────────────────────────────
    @Transactional
    public void deleteUser(String email) {
        String cleanEmail = normalizeEmail(email);
        if (!cleanEmail.equals(ADMIN_EMAIL)) {
            candidateRepository.findByUserEmailOrderByScoreDesc(cleanEmail)
                    .forEach(c -> candidateRepository.deleteById(c.getId()));
            userRepository.deleteByEmail(cleanEmail);
        }
    }

    // ── Stats ──────────────────────────────────────────────────────────────────
    public long totalUsers()      { return userRepository.findAll().stream().filter(u -> !"ADMIN".equals(u.getRole())).count(); }
    public long totalCandidates() { return candidateRepository.count(); }

    // ── Seed ───────────────────────────────────────────────────────────────────
    private void seedData() {
        if (!userRepository.existsByEmail(ADMIN_EMAIL)) {
            userRepository.save(new AppUser("Admin", ADMIN_EMAIL, "Admin@12345", "ADMIN"));
        }
        if (!userRepository.existsByEmail(DEMO_EMAIL)) {
            userRepository.save(new AppUser("Archana Yadav", DEMO_EMAIL, "Skill@12345", "USER"));
        }
        backfillUnownedCandidates();
        if (candidateRepository.count() == 0) {
            candidateRepository.save(new Candidate(DEMO_EMAIL, "Archana Yadav", "Java Full Stack Developer",
                    List.of("HTML","CSS","JavaScript","MySQL","Databases","Operating Systems","Software Modelling","Cyber Security","MongoDB","Spring","React","Excel"), 74));
            candidateRepository.save(new Candidate(DEMO_EMAIL, "Riya Sharma", "Frontend Developer", List.of("HTML","CSS","JavaScript","React"), 68));
            candidateRepository.save(new Candidate(DEMO_EMAIL, "Aman Verma",  "Database Developer",  List.of("MySQL","Excel","Java"), 61));
        }
    }

    private void backfillUnownedCandidates() {
        candidateRepository.findByUserEmailIsNull().forEach(c -> {
            c.setUserEmail(DEMO_EMAIL);
            candidateRepository.save(c);
        });
    }

    private String normalizeEmail(String email) { return email == null ? "" : email.trim().toLowerCase(); }
}
