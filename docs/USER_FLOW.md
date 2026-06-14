# User Flow

This is how different users can check their skill gap from upload to ranking.

## Public User

1. Open `http://localhost:8080/`.
2. View Dashboard, Skills, Resume, Roadmap, Jobs, Users, and Analytics without login.
3. Toggle Light Mode or Dark Mode from the top-right button.
4. Scan resume text or upload a resume to see found and missing skills.

Public scans are shown immediately, but they are not stored as personal history.

## Logged-In User

1. Click `Login` from the top-right.
2. Login or create a new account.
3. Select a role from the Skills page.
4. Upload resume from the Resume page.
5. The app extracts resume text and compares it with role skills.
6. The app shows match percentage, found skills, missing skills, roadmap, project ideas, interview questions, and job match ranking.
7. The scan is saved in MySQL as personal history.

## Ranking

Candidate ranking is based on how many candidate skills match the selected role skills.

Data stored in MySQL:

- signed-up users
- candidate rankings
- resume scan history
- job description scan history
