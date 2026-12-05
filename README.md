# DevLearn SIS — IT Student Information System

**DevLearn SIS** is a full-stack Student Information System built with **Java 21**, **Spring Boot 3.5.x**, **Spring Security**, **Spring Data JPA**, **Flyway**, **PostgreSQL 16**, and **Thymeleaf + Tailwind CSS**. It supports academic course catalog management, course categories, student records, course enrollments, role-based access control, and interactive OpenAPI/Swagger documentation.

---

## UI Screenshots

> Place your screenshots inside `docs/screenshots/` before pushing to GitHub.

| Dashboard | Course Catalog |
| :---: | :---: |
| ![Dashboard](docs/screenshots/dashboard.png) | ![Course Catalog](docs/screenshots/courses.png) |

| Categories Management | Students & Enrollments |
| :---: | :---: |
| ![Categories](docs/screenshots/categories.png) | ![Enrollments](docs/screenshots/enrollments.png) |

---

## Tech Stack

* **Language & Framework:** Java 21, Spring Boot 3.5.16, Spring Web MVC, Spring Data JPA, Spring Security
* **Database & Migrations:** PostgreSQL 16 (`devlearn_db`), Flyway (`V1`, `V2`, `V3`, ...)
* **Frontend / Server Templates:** Thymeleaf, Tailwind CSS, Bootstrap Icons, Spring Security Thymeleaf Extras
* **API Documentation & Tooling:** SpringDoc OpenAPI (Swagger UI), Lombok, Maven

---

## Key Features

* **Role-Based Access Control (RBAC):**
  * `ROLE_ADMIN`: Full access to create, edit, and delete courses, categories, students, and enrollments.
  * `ROLE_USER` / `ROLE_STUDENT`: Read-only access to view academic data without mutation controls.
* **Course Catalog (`/courses` & `/api/courses`):** Create, edit, delete, and filter courses by code, title, or category, with flash alert notifications.
* **Categories (`/categories` & `/api/categories`):** Manage course categories with duplicate-name checks and protection against deleting categories with assigned courses.
* **Students & Enrollments (`/students`, `/enrollments`):** Manage student profiles (`studentCode`, `fullName`, `email`, `program`, `yearLevel`) and enroll students with status tracking (`ENROLLED`, `COMPLETED`, `DROPPED`).
* **Dashboard (`/dashboard` & `/`):** Overview of total courses, students, enrollments, categories, and recently added courses.

---

## Local Database Setup (`devlearn_db`)

1. Start your PostgreSQL 16 service and open `psql`:

```bash
psql -U postgres
