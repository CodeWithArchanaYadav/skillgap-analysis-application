# SkillGap Java App

This is the clean Java version of the combined SkillGap project. It uses Spring Boot, Spring Security, Thymeleaf, and simple Java services so the main feature logic stays in Java, with JavaScript only for small UI interactions.

## Included Features

- Java Spring Boot project structure
- Login, signup, logout, session security, BCrypt password hashing
- MySQL stored users, candidates, and analysis history
- Dark dashboard with left sidebar and top bar
- Role templates and skill-gap scoring
- Resume text and job description scanner
- Learning roadmap, project ideas, interview questions
- Jobs matcher
- User/candidate management
- Analytics by skill category
- Career coach response generator
- CSV and text report exports

## Run

Create a MySQL database first:

```sql
CREATE DATABASE skillgap_java_app;
```

Default database settings:

```text
Database: skillgap_java_app
Username: root
Password: empty
```

If your MySQL password is different, run these commands before starting:

```bash
set DB_USERNAME=root
set DB_PASSWORD=your_password
```

```bash
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080
```

Demo account:

```text
Email: demo@skillgap.local
Password: Skill@12345
```

Signed-up users, candidates, and logged-in resume/job scan history are stored in MySQL through Spring Data JPA.
