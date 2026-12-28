# ENSCS Database Project — Topic 2.1: School Management System

A 3NF PostgreSQL database and application for managing students, teachers, departments, courses, practical works (TPs), schedules, enrollments, and automated GPA calculation.

**Deadline:** January 17, 2027

---

## Repository Contents

| File / Folder | Description |
| :--- | :--- |
| `school_db_backup.sql` | Full PostgreSQL 19 dump (tables, constraints, GPA views, and sample data) |
| `seed.sql` | Standalone `INSERT` script with realistic sample data and SHA-256 hashed passwords |
| `sql/schema.sql` | Clean DDL schema + GPA views *(to be added)* |
| `sql/queries.sql` | 8 analytical SQL queries *(to be added)* |
| `sql/security_roles.sql` | RBAC roles and `GRANT`/`REVOKE` rules *(to be added)* |
| `gui/` | Minimalist desktop GUI using Prepared Statements *(to be added)* |
| `docs/` | ERD image (`erd.png`) and test screenshots *(to be added)* |

---

## Quick Setup (Run Locally)

1. Accept the collaborator invite, then clone the repository:
   ```bash
   git clone [https://github.com/bassettanjiro-beep/ENSCS_School_DB.git](https://github.com/bassettanjiro-beep/ENSCS_School_DB.git)
   cd ENSCS_School_DB
   ```
2. Open `psql` (PostgreSQL 19 recommended) and restore the full backup:
   ```sql
   CREATE DATABASE school_db;
   \c school_db
   \i C:/path/to/ENSCS_School_DB/school_db_backup.sql
   ```
   *(Replace `C:/path/to/` with your local folder path using forward slashes `/` on Windows. Alternatively, run `schema.sql` followed by `seed.sql` on a fresh empty database.)*
3. Verify the tables and GPA views:
   ```sql
   \dt
   SELECT * FROM v_student_semester_gpa ORDER BY semester_gpa DESC;
   ```

### Test Accounts (`users` table — SHA-256 hashed)
* **Admin:** `admin_sys` / `admin123`
* **Teacher:** `t_belayadi` / `teacher123`
* **Student:** `s_ahmed` / `student123`

---

## Database Structure (10 Tables + 2 Views)

* **`users`** — Authentication and role management (`ADMIN`, `TEACHER`, `STUDENT`)
* **`departments`** — Academic departments
* **`students`** — Student profiles (1:1 with `users`)
* **`teachers`** — Instructor profiles (1:1 with `users`)
* **`rooms`** — Classrooms and labs with capacity check
* **`courses`** — Modules with semester and coefficient
* **`practical_works`** — TPs / lab assignments linked to courses and teachers
* **`enrollments`** — M:N link between students and courses per academic year
* **`grades`** — Assessments (`EXAM`, `TP`, `TD`, `QUIZ`) enforcing `CHECK (grade >= 0 AND grade <= 20)`
* **`schedules`** — Weekly timetable slots with `CHECK (end_time > start_time)`

**GPA Views:**
* `v_student_course_averages` — Weighted average per student per course
* `v_student_semester_gpa` — Overall semester GPA weighted by course coefficient

---

## Progress & Remaining Work

### Done (~75%)
- [x] 3NF database schema (10 tables, PK/FK/`UNIQUE`/`CHECK` constraints, SHA-256 password hashing)
- [x] Database challenge solved (`0–20` grade check +
