# Create Project One By One

This file explains the project in a simple sequence so each feature is easy to understand and improve.

## 1. Base Java Project

Files:

- `pom.xml`
- `src/main/java/com/skillgapfusion/SkillGapFusionApplication.java`
- `src/main/resources/application.properties`

Purpose:

- Starts the Spring Boot app.
- Uses Java 17.
- Adds Spring Web, Thymeleaf, Spring Security, validation, and testing dependencies.

## 2. Security And Login

Files:

- `src/main/java/com/skillgapfusion/security/SecurityConfig.java`
- `src/main/java/com/skillgapfusion/controller/AuthController.java`
- `src/main/resources/templates/login.html`
- `src/main/resources/templates/signup.html`

Purpose:

- Login page.
- Signup page.
- BCrypt password hashing.
- Session protection.
- Logout.

Demo login:

- Email: `demo@skillgap.local`
- Password: `Skill@12345`

## 3. Skill Models

Files:

- `src/main/java/com/skillgapfusion/model/Skill.java`
- `src/main/java/com/skillgapfusion/model/Candidate.java`
- `src/main/java/com/skillgapfusion/model/AppUser.java`
- `src/main/java/com/skillgapfusion/model/ScanResult.java`
- `src/main/java/com/skillgapfusion/model/DashboardData.java`
- `src/main/java/com/skillgapfusion/model/JobMatch.java`

Purpose:

- Keeps data simple and readable.
- Represents skills, users, candidates, scan results, dashboard data, and jobs.

## 4. Your Skill Profile

File:

- `src/main/java/com/skillgapfusion/service/SkillService.java`

Your included skills:

- HTML
- CSS
- JavaScript
- MySQL
- Databases
- Operating Systems
- Software Modelling
- Cyber Security
- MongoDB basics
- Spring basics
- React basics
- Excel

Extra added skills:

- Java
- Spring Boot
- REST APIs
- Authentication
- Spring Security
- Secure coding
- Database design
- Threat modelling

## 5. Dashboard

Files:

- `src/main/resources/templates/dashboard.html`
- `src/main/java/com/skillgapfusion/model/DashboardData.java`
- `src/main/java/com/skillgapfusion/service/SkillService.java`

Purpose:

- Shows readiness percentage.
- Shows critical skill gaps.
- Shows resume match and job match.
- Shows priority skills.
- Shows top candidates.

## 6. Skill Matrix

Files:

- `src/main/resources/templates/skills.html`
- `src/main/java/com/skillgapfusion/service/SkillService.java`

Purpose:

- Select role path.
- Add new skills.
- Update current and required levels.
- Delete skills.
- Calculate skill gaps.

## 7. Resume And Job Scanner

Files:

- `src/main/resources/templates/resume.html`
- `src/main/java/com/skillgapfusion/service/SkillService.java`

Purpose:

- Paste resume text.
- Paste job description.
- Find matched skills.
- Find missing skills.
- Calculate match percentage.

## 8. Roadmap And Interview

Files:

- `src/main/resources/templates/roadmap.html`
- `src/main/java/com/skillgapfusion/service/RoadmapService.java`
- `src/main/java/com/skillgapfusion/service/CoachService.java`

Purpose:

- Creates a learning plan.
- Suggests project ideas.
- Generates interview questions.
- Gives career coach replies.

## 9. Jobs Matcher

Files:

- `src/main/resources/templates/jobs.html`
- `src/main/java/com/skillgapfusion/service/JobService.java`

Purpose:

- Shows job roles.
- Compares job skills with your current skills.
- Shows match percentage.

## 10. Users And Candidates

Files:

- `src/main/resources/templates/users.html`
- `src/main/java/com/skillgapfusion/service/UserService.java`

Purpose:

- Shows candidate list.
- Adds candidates.
- Deletes candidates.
- Calculates candidate score.

## 11. Analytics And Reports

Files:

- `src/main/resources/templates/analytics.html`
- `src/main/java/com/skillgapfusion/service/ReportService.java`

Purpose:

- Shows category readiness.
- Shows report preview.
- Downloads report.
- Downloads skills CSV.

## 12. Dark UI And Small JavaScript

Files:

- `src/main/resources/static/css/style.css`
- `src/main/resources/static/js/app.js`
- `src/main/resources/templates/fragments.html`

Purpose:

- Dark aesthetic design.
- Left sidebar.
- Top bar.
- Confirmation before delete.
- Text counters for scanner pages.

## Next Improvements

These can be added one by one later:

- MySQL database storage.
- MongoDB notes/resources section.
- Admin and student roles.
- Real resume PDF upload.
- Charts using JavaScript.
- REST API endpoints.
- Stronger multi-factor authentication.
