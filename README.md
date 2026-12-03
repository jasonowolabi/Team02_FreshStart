# FreshStart Backend (CPE434 — Team 02)

A complete Spring Boot 3.4 (Java 21) REST API backend implementing the **FreshStart** onboarding and student guidance platform proposed by Team 02.

## Architecture & Modules
- **Domain Model (`com.freshstart.model`)**: `User` (`JOINED` inheritance to `Student` and `Admin`), `VerifiableContent` mapped superclass, `OnboardingGuide`, `Checklist`, `ChecklistItem`, `CampusLocation`, `AcademicGuide`, `ServiceDirectory`, `Category`, and `FAQ`.
- **Security (`com.freshstart.security` & `config.SecurityConfig`)**: Stateless JWT authentication with BCrypt password hashing and Role-Based Access Control (`ROLE_STUDENT` vs. `ROLE_ADMIN`).
- **Core Modules (`controller` & `service`)**:
  1. **Pre-Resumption Checklist**: Clone tasks from onboarding guides, add/remove custom items, toggle completion, and calculate real-time progress percentages.
  2. **Campus Navigation**: Filter campus points of interest by `BuildingType` (`LECTURE_HALL`, `HOSTEL`, `LIBRARY`, `HEALTH_CENTRE`, etc.) and search by keyword.
  3. **Academic Orientation**: Filter guides by `GuideType` (`GRADING_SYSTEM`, `COURSE_REGISTRATION`, `LECTURE_ETIQUETTE`, `LIBRARY_USAGE`, `ACADEMIC_CALENDAR`) and search content.
  4. **Support & Services Directory**: Searchable directory of verified university offices, emails, phone numbers, and locations.
  5. **Search & FAQ Engine**: Categorized and tagged FAQs with keyword filtering and pagination.
  6. **Admin Verification & Content Management**: Dedicated `/api/v1/admin/**` endpoints supporting CRUD and official `verifyInformation()` audit timestamps.

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+

### Run Locally (In-Memory H2 Database with Seeded Data)
```bash
mvn spring-boot:run
```
- **API Base URL:** `http://localhost:8080/api/v1`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **H2 Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:freshstartdb`, User: `sa`, Password: empty)

### Pre-Seeded Test Accounts (`DataSeeder`)
- **Admin:** `admin@freshstart.edu.ng` / `Admin123!`
- **Student:** `amina.okafor@student.edu.ng` / `Student123!`

### Run With PostgreSQL (Production Profile)
```bash
DB_URL=jdbc:postgresql://localhost:5432/freshstart DB_USERNAME=postgres DB_PASSWORD=secret mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Run Automated Tests
```bash
mvn test
```
