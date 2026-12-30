# WTN-FullStack-Practice

**Student:** Sattar Khan (`2300039082`)  
**Program:** Wipro TalentNext (WTN) — Phase 2 Java Full Stack (React JS / Angular + Spring Boot Microservices)

This single repository follows the official **Wipro TalentNext daily student submission format** and contains:
1. **Day-wise Hands-on Lab Practice Exercises (`Day-01` to `Day-32`)** — Backend, React JS, TypeScript & Angular
2. **Individual Capstone Project (`Capstone-Project/`)** — **Project 16: Event Management and Ticket Booking System (`EventHub`)**

## Repository Structure

```text
WTN-FullStack-Practice/
├── Day-01-Spring-REST/                  # Spring REST API Fundamentals (Student CRUD + Postman)
├── Day-02-Spring-Data-JPA/              # Spring Data JPA & MySQL Connectivity
├── Day-03-JPA-Advanced/                 # Pagination, Sorting, Relationships & JPQL
├── Day-04-Exception-Handling/           # Custom Exceptions, @ControllerAdvice & @Valid
├── Day-05-Spring-Testing/               # JUnit 5, Mockito & MockMvc Tests
├── Day-06-OpenAPI-Swagger/              # Springdoc OpenAPI / Swagger UI
├── Day-07-Monolith-Intro/               # Monolithic Student Management + Architecture Notes
├── Day-08-Microservices-Conversion/     # Student (8081), Course (8082), Marks (8083) Services
├── Day-09-Eureka-OpenFeign/             # Eureka Server + OpenFeign + LoadBalancer
├── Day-10-API-Gateway/                  # Spring Cloud API Gateway Routing
├── Day-11-Resilience4J-CircuitBreaker/  # Circuit Breaker & Fallback Handling
├── Day-12-Kafka-Event-Driven/           # Apache Kafka Producer, Consumer & student-events Topic
├── Day-13-GenAI-Backend-MiniProject/    # GenAI Exercises & Backend Mini-Project Summary
├── Day-14-React-Intro/                  # React + Vite Setup & Welcome Component
├── Day-15-React-Components/             # Header, Footer, StudentList, StudentDetails & StudentCard
├── Day-16-React-Props-State/            # Props, Counter, Marks Calculator & Student Search
├── Day-17-React-Events-Refs-Lifecycle/  # Events, useRef, Class Lifecycle & useEffect
├── Day-18-React-Forms/                  # Controlled, Uncontrolled & Validated Registration Form
├── Day-19-React-HOC-RenderProps/        # withLogger HOC, Render Props & Pattern Comparison
├── Day-20-React-Context-Router/         # React Router, Context API, AuthContext & Protected Routes
├── Day-21-React-Routing-NodeJS/         # Nested/Dynamic Routing & Node.js HTTP/JSON Servers
├── Day-22-React-Backend-Integration/    # React + Axios Full CRUD with Spring Boot REST API
├── Day-23-React-Mini-Project/           # Integrated React Student Management Mini-Project
├── Day-24-TypeScript/                   # Basics, Classes, Inheritance, Interfaces & OOP
├── Day-25-Angular-CLI/                  # Angular CLI Setup & Core Components
├── Day-26-Angular-DataBinding/          # Interpolation, Property, Event & ngModel Binding
├── Day-27-Angular-Directives-Pipes/     # @if/@for/@switch, ngClass/ngStyle & Built-in Pipes
├── Day-28-Angular-Component-Communication/ # @Input, @Output, EventEmitter & Reusable Cards
├── Day-29-Angular-Lifecycle/            # ngOnChanges, ngOnInit & ngOnDestroy Hooks
├── Day-30-Angular-Services-DI/          # StudentService CRUD & Dependency Injection
├── Day-31-Angular-Routing-HTTP/         # Routes & HttpClient REST Integration
├── Day-32-Angular-Forms-Material/       # Reactive/Template Forms & Angular Material Notes
├── Capstone-Project/                    # Project 16: EventHub (Full-Stack Microservices)
│   ├── eureka-server/                   # Port 8761 - Service Discovery
│   ├── api-gateway/                     # Port 8090 - Spring Cloud Gateway + JWT Filter + CORS
│   ├── auth-service/                    # Port 8081 - Spring Security + JWT + RBAC
│   ├── event-service/                   # Port 8082 - Events + Categories + Organizer + Search/Pagination
│   ├── ticket-service/                  # Port 8083 - Bookings + ZXing QR Passes + Check-In + Reports + Resilience4J + Kafka
│   ├── payment-service/                 # Port 8084 - Payments + Transaction Ref + Refunds + Kafka
│   ├── notification-service/            # Port 8085 - Kafka Consumer + REST Fallback Logs
│   ├── frontend/                        # Port 5173 - React JS (Vite) + React Router + Axios
│   ├── database/                        # MySQL Workbench SQL scripts
│   ├── postman/                         # Postman collection (port 8090)
│   ├── documentation/                   # Architecture Mermaid diagrams & Viva/Demo guide
│   └── screenshots/                     # Demo screenshots
└── README.md
```

Each day-wise folder follows the standard layout: `src/`, `screenshots/`, and `README.md`.

---

## How to Clone & Run the Capstone Project Locally

### 1. Clone the Repository
```cmd
git clone https://github.com/2300039082/WTN-FullStack-Practice.git
cd WTN-FullStack-Practice\Capstone-Project
```

### 2. Set Up MySQL Databases (in MySQL Workbench)
Run these scripts in order from `Capstone-Project/database/`:
1. `01_create_databases.sql`
2. `02_schema_tables.sql`
3. `03_seed_data.sql`

### 3. Configure Your MySQL Password
Run in PowerShell inside `Capstone-Project/`:
```powershell
.\set-mysql-password.ps1 -Password "YOUR_MYSQL_PASSWORD"
```
*(Or manually replace `YOUR_MYSQL_PASSWORD` inside `src/main/resources/application.properties` of `auth-service`, `event-service`, `ticket-service`, `payment-service`, and `notification-service`.)*

### 4. Import & Run Microservices (Eclipse Enterprise / IntelliJ)
1. **File → Import → Maven → Existing Maven Projects** → select `WTN-FullStack-Practice/Capstone-Project` → keep all **7** projects checked → **Finish**.
2. Start each `*Application.java` in this exact order:
   1. `eureka-server` (`8761`) — verify at `http://localhost:8761`
   2. `auth-service` (`8081`)
   3. `event-service` (`8082`)
   4. `payment-service` (`8084`)
   5. `notification-service` (`8085`)
   6. `ticket-service` (`8083`)
   7. `api-gateway` (`8090`)

### 5. Run the React Frontend
```cmd
cd WTN-FullStack-Practice\Capstone-Project\frontend
npm install
npm run dev
```
Open **`http://localhost:5173`** in your browser.

### Default Demo Accounts (Auto-seeded by `auth-service`)
| Role | Email | Password |
|------|-------|----------|
| **Admin** | `admin@eventhub.com` | `Admin@123` |
| **Organizer** | `organizer@eventhub.com` | `Organizer@123` |
| **Student** | `student@eventhub.com` | `Student@123` |

## Documentation & Submission Links
- Detailed Capstone guide (Kafka toggle, Swagger URLs, JUnit tests): [Capstone-Project/README.md](Capstone-Project/README.md)
- System architecture & diagrams: [Capstone-Project/documentation/ARCHITECTURE.md](Capstone-Project/documentation/ARCHITECTURE.md)
- Demo walkthrough & viva Q&A: [Capstone-Project/documentation/VIVA_AND_DEMO_GUIDE.md](Capstone-Project/documentation/VIVA_AND_DEMO_GUIDE.md)
- Postman collection: [Capstone-Project/postman/Event-Management-Capstone.postman_collection.json](Capstone-Project/postman/Event-Management-Capstone.postman_collection.json)
- Screenshots checklist (for remaining captures): [SCREENSHOTS_CHECKLIST.md](SCREENSHOTS_CHECKLIST.md)

## Capstone Live Screenshots

![EventHub Live](Capstone-Project/screenshots/03-eventhub-home-live.png)
![QR Ticket Pass](Capstone-Project/screenshots/04-qr-ticket-pass.png)
![Check-In Approved](Capstone-Project/screenshots/05-checkin-approved.png)
![Organizer Dashboard](Capstone-Project/screenshots/06-organizer-dashboard.png)
![Admin Panel](Capstone-Project/screenshots/07-admin-panel.png)
![Eureka Dashboard](Capstone-Project/screenshots/01-eureka-dashboard.png)
![Eclipse Microservices](Capstone-Project/screenshots/02-eclipse-microservices.png)
![JUnit Tests](Capstone-Project/screenshots/10-junit-tests.png)
