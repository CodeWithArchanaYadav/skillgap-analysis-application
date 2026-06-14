package com.skillgapfusion.service;

import com.skillgapfusion.model.Candidate;
import com.skillgapfusion.model.DashboardData;
import com.skillgapfusion.model.ScanResult;
import com.skillgapfusion.model.Skill;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class SkillService {
    private String selectedRole = null;
    private final List<Skill> skills = new ArrayList<>();
    private ScanResult lastResumeScan = new ScanResult(List.of(), List.of(), 0);
    private ScanResult lastJobScan = new ScanResult(List.of(), List.of(), 0);

    public SkillService() {
        // No default role — user must explicitly select a role
    }

    public List<String> roleNames() {
        return List.copyOf(roleTemplates().keySet());
    }

    public String selectedRole() {
        return selectedRole;
    }

    public void loadRole(String role) {
        if (role == null || role.isBlank() || !roleTemplates().containsKey(role)) {
            selectedRole = null;
            skills.clear();
            return;
        }
        selectedRole = role;
        skills.clear();
        skills.addAll(copySkills(roleTemplates().get(selectedRole)));
    }

    public List<Skill> allSkills() {
        removeInvalidSkills();
        return skills;
    }

    public void addSkill(String name, String category, int currentLevel, int requiredLevel) {
        String cleanName = cleanText(name);
        String cleanCategory = cleanText(category);
        if (!isValidSkillName(cleanName)) {
            return;
        }
        if (cleanCategory.isBlank()) {
            cleanCategory = "Custom";
        }
        skills.add(new Skill(cleanName, cleanCategory, clamp(currentLevel, 0, 5), clamp(requiredLevel, 1, 5), List.of(cleanName)));
    }

    public void updateSkill(int index, int currentLevel, int requiredLevel) {
        if (index < 0 || index >= skills.size()) {
            return;
        }
        Skill skill = skills.get(index);
        skill.setCurrentLevel(clamp(currentLevel, 0, 5));
        skill.setRequiredLevel(clamp(requiredLevel, 1, 5));
    }

    public void removeSkill(int index) {
        if (index >= 0 && index < skills.size()) {
            skills.remove(index);
        }
    }

    public DashboardData dashboard(List<Candidate> candidates) {
        removeInvalidSkills();
        return new DashboardData(
                readiness(),
                (int) skills.stream().filter(skill -> skill.getGap() >= 2).count(),
                prioritySkills(),
                candidates.stream().sorted(Comparator.comparing(Candidate::getScore).reversed()).limit(5).toList(),
                categoryReadiness()
        );
    }

    public int readiness() {
        removeInvalidSkills();
        int required = skills.stream().mapToInt(Skill::getRequiredLevel).sum();
        int earned = skills.stream().mapToInt(skill -> Math.min(skill.getCurrentLevel(), skill.getRequiredLevel())).sum();
        return required == 0 ? 0 : Math.round((earned * 100f) / required);
    }

    public List<Skill> prioritySkills() {
        removeInvalidSkills();
        return skills.stream()
                .sorted(Comparator.comparing(Skill::getGap).reversed())
                .limit(6)
                .toList();
    }

    public Map<String, Integer> categoryReadiness() {
        removeInvalidSkills();
        Map<String, List<Skill>> grouped = skills.stream().collect(Collectors.groupingBy(Skill::getCategory, LinkedHashMap::new, Collectors.toList()));
        Map<String, Integer> result = new LinkedHashMap<>();
        grouped.forEach((category, items) -> {
            int required = items.stream().mapToInt(Skill::getRequiredLevel).sum();
            int earned = items.stream().mapToInt(skill -> Math.min(skill.getCurrentLevel(), skill.getRequiredLevel())).sum();
            result.put(category, required == 0 ? 0 : Math.round((earned * 100f) / required));
        });
        return result;
    }

    public ScanResult scanText(String text, boolean resume) {
        removeInvalidSkills();
        String source = normalize(text);
        if (source.isBlank()) {
            ScanResult empty = new ScanResult(List.of(), List.of(), 0);
            if (resume) {
                lastResumeScan = empty;
            } else {
                lastJobScan = empty;
            }
            return empty;
        }
        List<String> found = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Skill skill : skills) {
            if (!isValidSkillName(skill.getName())) {
                continue;
            }
            boolean matched = normalize(skill.getName()).contains(source) || source.contains(normalize(skill.getName()));
            for (String keyword : skill.getKeywords()) {
                matched = matched || source.contains(normalize(keyword));
            }
            if (matched) {
                found.add(skill.getName());
            } else {
                missing.add(skill.getName());
            }
        }
        int percent = skills.isEmpty() ? 0 : Math.round((found.size() * 100f) / skills.size());
        ScanResult result = new ScanResult(found, missing, percent);
        if (resume) {
            lastResumeScan = result;
        } else {
            lastJobScan = result;
        }
        return result;
    }

    public ScanResult lastResumeScan() {
        return lastResumeScan;
    }

    public ScanResult lastJobScan() {
        return lastJobScan;
    }

    public int scoreCandidate(List<String> candidateSkills) {
        removeInvalidSkills();
        if (skills.isEmpty()) {
            return 0;
        }
        int match = 0;
        for (Skill required : skills) {
            String requiredName = normalize(required.getName());
            boolean hasSkill = candidateSkills.stream()
                    .map(this::normalize)
                    .anyMatch(candidateSkill -> requiredName.equals(candidateSkill)
                            || requiredName.contains(candidateSkill)
                            || candidateSkill.contains(requiredName));
            if (hasSkill) {
                match++;
            }
        }
        return Math.round((match * 100f) / skills.size());
    }

    private Map<String, List<Skill>> roleTemplates() {
        Map<String, List<Skill>> roles = new LinkedHashMap<>();
        roles.put("Java Full Stack Developer", List.of(
                skill("HTML", "Frontend", 4, 5, "html5", "semantic html"),
                skill("CSS", "Frontend", 4, 5, "responsive", "grid", "flexbox"),
                skill("JavaScript", "Frontend", 4, 5, "js", "dom", "fetch"),
                skill("React", "Frontend", 2, 4, "reactjs", "hooks", "components"),
                skill("Java", "Backend", 3, 5, "core java", "oops"),
                skill("Spring Boot", "Backend", 2, 5, "spring", "spring mvc"),
                skill("REST APIs", "Backend", 2, 4, "api", "json"),
                skill("MySQL", "Database", 4, 5, "sql", "database"),
                skill("MongoDB", "Database", 2, 3, "nosql", "mongodb"),
                skill("Authentication", "Security", 2, 4, "login", "spring security", "bcrypt"),
                skill("Cyber Security", "Security", 3, 4, "owasp", "secure coding"),
                skill("Software Modelling", "Design", 3, 4, "uml", "use case", "class diagram"),
                skill("Operating Systems", "Core CS", 3, 4, "os", "process", "memory"),
                skill("Excel", "Data", 4, 4, "spreadsheet", "pivot")
        ));
        roles.put("Secure Web Developer", List.of(
                skill("HTML/CSS/JS", "Frontend", 4, 5, "html", "css", "javascript"),
                skill("React", "Frontend", 2, 4, "react", "components"),
                skill("Spring Security", "Security", 2, 5, "csrf", "session", "bcrypt"),
                skill("OWASP Basics", "Security", 3, 5, "xss", "sql injection", "owasp"),
                skill("MySQL", "Database", 4, 4, "sql"),
                skill("Secure API Design", "Backend", 2, 4, "rest", "validation"),
                skill("Threat Modelling", "Design", 2, 4, "threat", "risk")
        ));
        roles.put("Database Application Developer", List.of(
                skill("MySQL", "Database", 4, 5, "joins", "indexes"),
                skill("Database Design", "Database", 3, 5, "normalization", "er diagram"),
                skill("MongoDB", "Database", 2, 4, "collection", "document"),
                skill("Spring Data", "Backend", 2, 4, "jpa", "repository"),
                skill("Java", "Backend", 3, 4, "oops"),
                skill("Excel Reporting", "Data", 4, 4, "excel", "report")
        ));
        roles.put("Frontend Developer", List.of(
                skill("HTML", "Frontend", 4, 5, "semantic html", "html5"),
                skill("CSS", "Frontend", 4, 5, "responsive", "flexbox", "grid"),
                skill("JavaScript", "Frontend", 4, 5, "dom", "fetch", "es6"),
                skill("React", "Frontend", 2, 5, "hooks", "components", "reactjs"),
                skill("UI Design Basics", "Design", 2, 4, "layout", "wireframe"),
                skill("Accessibility", "Quality", 1, 3, "aria", "a11y"),
                skill("Git/GitHub", "Tools", 2, 4, "git", "github")
        ));
        roles.put("Backend Developer", List.of(
                skill("Java", "Backend", 3, 5, "core java", "oops"),
                skill("Spring Boot", "Backend", 2, 5, "spring mvc", "controller"),
                skill("REST APIs", "Backend", 2, 5, "json", "api"),
                skill("MySQL", "Database", 4, 5, "sql", "joins"),
                skill("JPA/Hibernate", "Database", 2, 4, "repository", "entity"),
                skill("Authentication", "Security", 2, 4, "login", "bcrypt"),
                skill("Testing", "Quality", 1, 3, "junit", "mockito")
        ));
        roles.put("MERN Stack Beginner", List.of(
                skill("HTML/CSS/JS", "Frontend", 4, 5, "html", "css", "javascript"),
                skill("React", "Frontend", 2, 5, "components", "hooks"),
                skill("Node.js", "Backend", 1, 4, "node", "express"),
                skill("REST APIs", "Backend", 2, 4, "api", "json"),
                skill("MongoDB", "Database", 2, 5, "document", "collection"),
                skill("Authentication", "Security", 2, 4, "jwt", "password")
        ));
        roles.put("Cybersecurity Analyst", List.of(
                skill("Cyber Security", "Security", 3, 5, "security", "risk"),
                skill("OWASP Top 10", "Security", 2, 5, "xss", "sql injection", "csrf"),
                skill("Operating Systems", "Core CS", 3, 4, "windows", "linux", "process"),
                skill("Networking Basics", "Core CS", 2, 4, "tcp", "dns", "ip"),
                skill("Secure Coding", "Security", 2, 4, "validation", "encryption"),
                skill("Incident Response", "Security", 1, 3, "triage", "logs")
        ));
        roles.put("Cloud Engineer", List.of(
                skill("Cloud Fundamentals", "Cloud", 2, 5, "aws", "azure", "gcp", "cloud computing"),
                skill("Linux Administration", "Core CS", 3, 5, "linux", "shell", "server"),
                skill("Networking Basics", "Core CS", 2, 5, "vpc", "subnet", "dns", "tcp"),
                skill("Docker", "DevOps", 1, 4, "container", "image"),
                skill("Kubernetes Basics", "DevOps", 1, 4, "k8s", "cluster", "pod"),
                skill("Infrastructure as Code", "DevOps", 1, 4, "terraform", "iac"),
                skill("Monitoring", "Operations", 1, 4, "cloudwatch", "logs", "metrics"),
                skill("Cloud Security", "Security", 2, 4, "iam", "permissions", "security group")
        ));
        roles.put("AI/ML Engineer", List.of(
                skill("Python", "Programming", 3, 5, "python", "pandas", "numpy"),
                skill("Machine Learning", "AI", 1, 5, "ml", "supervised learning", "classification"),
                skill("Data Preprocessing", "Data", 2, 5, "cleaning", "feature engineering"),
                skill("Statistics", "Data", 2, 4, "probability", "metrics"),
                skill("Model Evaluation", "AI", 1, 4, "accuracy", "precision", "recall", "confusion matrix"),
                skill("Deep Learning Basics", "AI", 1, 4, "tensorflow", "pytorch", "neural network"),
                skill("APIs for ML", "Backend", 2, 4, "flask", "fastapi", "rest api"),
                skill("MLOps Basics", "DevOps", 1, 3, "model deployment", "mlflow", "pipeline")
        ));
        roles.put("DevOps Engineer", List.of(
                skill("Linux Administration", "Core CS", 3, 5, "linux", "bash", "terminal"),
                skill("Git/GitHub", "Tools", 2, 5, "git", "github", "version control"),
                skill("CI/CD Pipelines", "DevOps", 1, 5, "jenkins", "github actions", "pipeline"),
                skill("Docker", "DevOps", 1, 5, "container", "dockerfile", "image"),
                skill("Kubernetes", "DevOps", 1, 4, "k8s", "deployment", "service"),
                skill("Cloud Deployment", "Cloud", 1, 4, "aws", "azure", "hosting"),
                skill("Monitoring and Logging", "Operations", 1, 4, "prometheus", "grafana", "logs"),
                skill("Scripting", "Programming", 2, 4, "bash", "python", "automation")
        ));
        roles.put("Mobile App Developer", List.of(
                skill("Mobile UI Design", "Mobile", 2, 5, "mobile layout", "responsive", "material design"),
                skill("Flutter", "Mobile", 1, 5, "dart", "flutter", "widgets"),
                skill("Android Basics", "Mobile", 2, 4, "android", "activity", "kotlin"),
                skill("REST API Integration", "Backend", 2, 4, "api", "json", "http"),
                skill("Local Storage", "Database", 2, 4, "sqlite", "room", "shared preferences"),
                skill("Authentication", "Security", 2, 4, "login", "firebase auth", "jwt"),
                skill("App Testing", "Quality", 1, 4, "unit testing", "debugging", "emulator"),
                skill("Play Store Deployment", "Deployment", 1, 3, "apk", "release", "publishing")
        ));
        roles.put("Data Analyst", List.of(
                skill("Excel", "Data", 4, 5, "pivot", "vlookup", "spreadsheet"),
                skill("SQL", "Database", 4, 5, "joins", "mysql"),
                skill("Data Cleaning", "Data", 2, 4, "cleaning", "preprocessing"),
                skill("Power BI", "Visualization", 1, 4, "dashboard", "dax"),
                skill("Statistics", "Data", 2, 4, "probability", "hypothesis"),
                skill("Storytelling", "Communication", 2, 4, "presentation", "insights")
        ));
        roles.put("System Analyst", List.of(
                skill("Software Modelling", "Design", 3, 5, "uml", "use case", "class diagram"),
                skill("Requirement Analysis", "Design", 2, 5, "srs", "requirement"),
                skill("Database Design", "Database", 3, 4, "er diagram", "normalization"),
                skill("Operating Systems", "Core CS", 3, 4, "process", "memory"),
                skill("Excel Documentation", "Data", 4, 4, "excel", "tracking"),
                skill("Communication", "Soft Skill", 2, 4, "presentation", "stakeholder")
        ));
        roles.put("Software Tester", List.of(
                skill("Manual Testing", "Quality", 1, 5, "test case", "bug report"),
                skill("JavaScript Basics", "Frontend", 4, 4, "javascript"),
                skill("SQL", "Database", 4, 4, "mysql", "query"),
                skill("Security Testing Basics", "Security", 2, 3, "xss", "validation"),
                skill("API Testing", "Quality", 1, 4, "postman", "rest"),
                skill("Test Documentation", "Quality", 2, 4, "test plan", "test report")
        ));
        roles.put("Junior Java Full Stack Developer", List.of(
                skill("HTML", "Frontend", 4, 5, "html"),
                skill("CSS", "Frontend", 4, 5, "css"),
                skill("JavaScript", "Frontend", 4, 5, "javascript"),
                skill("Java", "Backend", 3, 5, "java", "oops"),
                skill("Spring Boot", "Backend", 2, 5, "spring boot"),
                skill("MySQL", "Database", 4, 5, "mysql", "database"),
                skill("Project Documentation", "Design", 2, 5, "srs", "uml", "report"),
                skill("Authentication", "Security", 2, 4, "login", "signup"),
                skill("Resume Analysis Logic", "Feature", 2, 4, "skill gap", "analysis")
        ));
        return roles;
    }

    private Skill skill(String name, String category, int current, int required, String... keywords) {
        return new Skill(name, category, current, required, List.of(keywords));
    }

    private void removeInvalidSkills() {
        skills.removeIf(skill -> skill == null || !isValidSkillName(skill.getName()));
    }

    private boolean isValidSkillName(String name) {
        String normalized = normalize(name);
        if (normalized.isBlank() || normalized.length() < 2) {
            return false;
        }
        return !List.of("archana yadav", "archana", "yadav", "name", "email", "phone", "address").contains(normalized);
    }

    private String cleanText(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    private List<Skill> copySkills(List<Skill> source) {
        return source.stream()
                .map(skill -> new Skill(skill.getName(), skill.getCategory(), skill.getCurrentLevel(), skill.getRequiredLevel(), List.copyOf(skill.getKeywords())))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#. ]", " ").replaceAll("\\s+", " ").trim();
    }
}
