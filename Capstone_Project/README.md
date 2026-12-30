# University Placement Management System (UPMS) — Capstone Project

A full-stack **University Placement Management System** built with a **Java 17 + Spring Boot 3.2.5 Microservices Architecture**, **Spring Security + JWT**, **Spring Data JPA**, **OpenFeign**, **Eureka Discovery Server**, **Spring Cloud Gateway**, **MySQL 8.0**, and a responsive **HTML5/CSS3/JS Frontend Dashboard**.

---

## Application Screenshots

### 1. Login & Authentication (`auth-service` + `api-gateway`)
JWT authentication with role-based access (`ADMIN`, `COMPANY`, `STUDENT`) and live API Gateway connectivity check.

![UPMS Login Page](docs/screenshots/01-login.png)

### 2. Placement Analytics Dashboard (`placement-service` + OpenFeign Aggregation)
Real-time KPIs aggregated across students, companies, drives, applications, tests, interviews, and final selections.

![Placement Analytics Dashboard](docs/screenshots/02-dashboard.png)

### 3. Student Management (`student-service`)
Student profiles with academic CGPA, branch, semester, active backlogs, and placement status tracking.

![Student Management](docs/screenshots/03-students.png)

### 4. Company Management (`company-service`)
Recruiter registration, HR contacts, and Admin approval/rejection workflow.

![Company Management](docs/screenshots/04-companies.png)

### 5. Placement Drives (`placement-service`)
Approved companies create placement drives with package, minimum CGPA, max backlogs, and allowed branch criteria.

![Placement Drives](docs/screenshots/05-placement-drives.png)

### 6. Eligibility Verification (`eligibility-service`)
OpenFeign CGPA, branch, and active backlog checks with persistent audit logs.

![Eligibility Verification](docs/screenshots/06-eligibility-check.png)

### 7. Application Tracking (`application-service`)
Student applications with eligibility enforcement, duplicate prevention (`409 Conflict`), and status lifecycle updates.

![Application Tracking](docs/screenshots/07-applications.png)

### 8. Aptitude & Technical Test Results (`placement-service`)
Record and review Aptitude, Technical, Coding, and Group Discussion scores with pass/fail evaluation.

![Aptitude and Technical Test Results](docs/screenshots/08-tests-results.png)

### 9. Interview Schedules (`placement-service`)
Schedule online/offline technical, HR, and managerial interviews and record outcomes/feedback.

![Interview Schedules](docs/screenshots/09-interviews.png)

### 10. Final Selections (`placement-service`)
Final offer decisions (`SELECTED`, `WAITLISTED`, `REJECTED`) with offered package details.

![Final Selections](docs/screenshots/10-final-selections.png)

### 11. Notifications Center (`notification-service`)
Automated notifications for drive creation, application submission, test results, interviews, and final selections with unread badge and mark-read actions.

![Notifications Center](docs/screenshots/11-notifications.png)

### 12. Eureka Service Registry (`eureka-server`)
All 8 client microservices registered and reporting status **`UP (1)`**.

![Eureka Service Registry](docs/screenshots/12-eureka-registry.png)

---

## Repository Structure

```text
WTN_Phase2_RollNumber/
├── Lab_Practice_Exercises/
├── Capstone_Project/
│   ├── Frontend/
│   │   ├── index.html
│   │   ├── styles.css
│   │   └── app.js                  # Configured for API Gateway :8888
│   ├── Backend/
│   │   ├── eureka-server/          # Port 8761
│   │   ├── api-gateway/            # Port 8888 (JWT Filter + CORS + Routing)
│   │   ├── auth-service/           # Port 8081 (placement_auth_db)
│   │   ├── student-service/        # Port 8082 (placement_student_db)
│   │   ├── company-service/        # Port 8083 (placement_company_db)
│   │   ├── placement-service/      # Port 8084 (placement_drive_db)
│   │   ├── eligibility-service/    # Port 8085 (placement_eligibility_db)
│   │   ├── application-service/    # Port 8086 (placement_application_db)
│   │   ├── notification-service/   # Port 8087 (placement_notification_db)
│   │   ├── database/
│   │   │   ├── init-databases.sql
│   │   │   └── seed-sample-data.sql
│   │   └── postman/
│   │       ├── University-Placement-Management-System.postman_collection.json
│   │       └── UPMS-Local.postman_environment.json
│   ├── docs/
│   │   └── screenshots/            # 12 live application screenshots embedded above
│   ├── build-all.bat
│   ├── start-all.bat
│   ├── start-frontend.bat
│   ├── stop-all.bat
│   └── README.md
└── .gitignore
```

---

## Prerequisites
- **Java JDK 17+**
- **Apache Maven 3.8+**
- **MySQL Server 8.0+** (`localhost:3306`)
- **Python 3.x** (to serve `Frontend/` on port `3000`)
- **Postman** *(optional, for API testing)*

---

## Quick Setup & Execution Steps

### 1. Database Setup (One-Time)
```bash
mysql -u root -p < Backend/database/init-databases.sql
mysql -u root -p < Backend/database/seed-sample-data.sql
```

### 2. Build All 9 Microservices
```bat
build-all.bat
```

### 3. Configure MySQL Credentials & Start Everything
Set your MySQL password as an environment variable (never commit passwords to GitHub!):
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
.\start-all.bat
```
Or run frontend only (if backend is already running):
```bat
start-frontend.bat
```

### 4. Access the Application
- **Frontend Web App:** http://localhost:3000
- **API Gateway:** http://localhost:8888
- **Eureka Dashboard:** http://localhost:8761
- **Default Admin Login:** `admin@university.edu` / `Admin@123`

### 5. Stop All Services
```bat
stop-all.bat
```

---

## API Testing (Postman)
1. Import both files from `Backend/postman/`.
2. Select **`UPMS - Local Environment`** (`baseUrl = http://localhost:8888`).
3. Run folders **`1` → `9`** in order to test the complete end-to-end placement workflow.
