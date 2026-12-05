# DevLearn SIS — IT Student Information System

**DevLearn SIS** is a full-stack Student Information System built with **Java 21**, **Spring Boot 3.5.x**, **Spring Security**, **Spring Data JPA**, **Flyway**, **PostgreSQL 16**, and **Thymeleaf + Tailwind CSS**. It supports academic course catalog management, course categories, student records, course enrollments, role-based access control (RBAC), custom login/logout flows, and interactive OpenAPI/Swagger documentation.

---

## UI Screenshots

| Dashboard | Course Catalog |
| :---: | :---: |
| ![Dashboard](docs/screenshots/dashboard.png) | ![Course Catalog](docs/screenshots/courses.png) |

| Categories Management | Students Directory |
| :---: | :---: |
| ![Categories](docs/screenshots/categories.png) | ![Students](docs/screenshots/students-enrollments.png) |

---

## Tech Stack

- **Language & Framework:** Java 21 (`jdk-21.0.10`), Spring Boot 3.5.16, Spring Web MVC, Spring Data JPA, Spring Security (`CustomUserDetailsService` + BCrypt)
- **Database & Migrations:** PostgreSQL 16 (`devlearn_db`), Flyway (`V1`–`V4`+ schema & seed migrations)
- **Frontend / Server Templates:** Thymeleaf, Thymeleaf Layout Dialect, Tailwind CSS, Spring Security Thymeleaf Extras (`sec:authorize`)
- **API Documentation & Tooling:** SpringDoc OpenAPI (Swagger UI), Lombok, MapStruct, Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

---

## Key Features

- **Role-Based Access Control (RBAC) & Authentication (`/login`, `/logout`):**
  - Custom `/login` page with logout redirect (`/login?logout`) and consistent 6-item sidebar navigation across views (`Dashboard`, `Courses`, `Categories`, `Students`, `Enrollments`, `Swagger API Docs`).
  - `ROLE_ADMIN`: Full CRUD access to create, edit, and delete courses, categories, students, and enrollments.
  - `ROLE_USER` / `ROLE_STUDENT`: Read-only access to view academic data, with create/edit/delete forms and action controls hidden via `sec:authorize`.
  - Separation between authentication/RBAC accounts in `users` (`ROLE_ADMIN`, `ROLE_USER`, `ROLE_STUDENT`) and academic profile records in `students`.
- **Course Catalog (`/courses` & `/api/courses`):** Create, edit, delete, and filter courses by code, title, or category, with flash alert notifications.
- **Categories (`/categories` & `/api/categories`):** Manage course categories with duplicate-name checks and protection against deleting categories with assigned courses.
- **Students & Enrollments (`/students`, `/enrollments`):** Manage student profiles (`studentCode`, `fullName`, `email`, `program`, `year`) and enroll students with status tracking (`ENROLLED`, `COMPLETED`, `DROPPED`).
- **Dashboard (`/dashboard` & `/`):** Overview of total courses, students, enrollments, categories, and recently added courses.

---

## Getting Started (For Friends, Reviewers & Instructors)

### Prerequisites
- **Java 21** (JDK 21 installed and configured in your IDE or `JAVA_HOME`)
- **PostgreSQL 16** running locally (port `5432`)
- **Git** (Maven Wrapper is already included in the repo—no separate Maven install required)

### 1. Clone the Repository
```bash
git clone <https://github.com/PhornSunnich/devlearn.git>
cd DevLearn

### 2. Create the Application Database (`devlearn_db`)
Start PostgreSQL 16 and open `psql` (or use **pgAdmin 4**):

```bash
psql -U postgres
```

Create the database:

```sql
CREATE DATABASE devlearn_db;
\q
```

### 3. Configure Database Credentials
Open `src/main/resources/application.yml` and update the datasource URL, username, and password to match your local PostgreSQL setup:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/devlearn_db
    username: postgres
    password: <your_postgres_password>
  flyway:
    enabled: true
    locations: classpath:db/migration
```

*(Tip: Avoid committing real production secrets—use local dev credentials or environment variables when sharing.)*

### 4. Run the Application
On startup, Flyway automatically runs the migrations in `src/main/resources/db/migration` to create tables and seed initial data.

- **Using Maven Wrapper (Windows PowerShell):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
- **Using Maven Wrapper (macOS / Linux):**
  ```bash
  ./mvnw spring-boot:run
  ```
- **Using IntelliJ IDEA:** Open the project with **JDK 21** selected and run `DevLearnApplication`.

### 5. View & Verify the Result
Once the server starts on port `8080`, open your browser:
- **Login & Web App:** `http://localhost:8080/login` (redirects to `/dashboard` or `/students` after sign-in)
- **Swagger / OpenAPI Docs:** `http://localhost:8080/swagger-ui.html` (or `/swagger-ui/index.html`)

To verify RBAC:
1. Sign in with an admin account (`ROLE_ADMIN`) to confirm **+ Add**, **Edit**, and **Delete** controls are visible and create/update/delete actions persist in PostgreSQL.
2. Click **Sign Out** and sign in with a `ROLE_USER` or `ROLE_STUDENT` test account to confirm read-only behavior (forms and mutation buttons hidden).

---

## Troubleshooting Flyway

### Checksum Mismatch (`FlywayValidateException`)
If a migration file (such as `V4__seed_test_users.sql`) is edited after already being applied to `devlearn_db`, repair the schema history checksum before starting the app:

```powershell
.\mvnw.cmd flyway:repair `
  "-Dflyway.url=jdbc:postgresql://localhost:5432/devlearn_db" `
  "-Dflyway.user=postgres" `
  "-Dflyway.password=<your_postgres_password>"
```

If you are setting up a brand-new `devlearn_db` from scratch on a fresh clone, Flyway will apply migrations cleanly without needing a repair. Ensure any passwords in `users` use valid BCrypt hashes (`$2a$10$...`) and `enabled = true`.
