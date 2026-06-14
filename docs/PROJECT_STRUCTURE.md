# Project Structure

The project uses simple, professional names based on feature responsibility.

## Java Source

```text
src/main/java/com/skillgapfusion/
  controller/
    AuthController.java          login and signup pages
    DashboardController.java     main dashboard
    SkillController.java         role selection and skill matrix
    ResumeController.java        resume upload, resume scan, job scan
    RoadmapController.java       learning plan, projects, interview, coach
    JobController.java           job match page
    CandidateController.java     candidate users and ranking
    AnalyticsController.java     analytics and scan history
    ExportController.java        CSV and report downloads

  service/
    UserService.java             user and candidate database logic
    SkillService.java            skill templates, scoring, scan logic
    ResumeService.java           resume file text extraction
    RoadmapService.java          learning plan and questions
    JobService.java              job matching logic
    CoachService.java            career coach response
    ReportService.java           report and CSV text generation
    AnalysisHistoryService.java  saved scan history
    PageDataService.java         common page data for templates

  model/
    AppUser.java
    Candidate.java
    Skill.java
    ScanResult.java
    JobMatch.java
    DashboardData.java
    AnalysisRecord.java

  repository/
    UserRepository.java
    CandidateRepository.java
    AnalysisRecordRepository.java

  security/
    SecurityConfig.java
```

## Templates

```text
src/main/resources/templates/
  dashboard.html
  skills.html
  resume.html
  roadmap.html
  jobs.html
  users.html
  analytics.html
  login.html
  signup.html
  fragments.html
```

## Static Files

```text
src/main/resources/static/css/
  style.css
  base.css
  layout.css
  forms.css
  components.css
  pages.css
  responsive.css

src/main/resources/static/js/
  app.js
  theme.js
  confirm-actions.js
  textarea-counter.js
```
