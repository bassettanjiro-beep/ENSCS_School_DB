# ENSCS school management system

Topic 2.1 · Introduction to Databases · 2026–2027

PostgreSQL stores academic records, validates marks and computes results. Java Swing provides a searchable desktop directory, a gradebook and eight reports. The project uses Java 17 language features and standard JDBC.

![Administrator overview](docs/overview.png)

## Quick start on Linux

Install a JDK (17 or newer), PostgreSQL server and client tools (tested with PostgreSQL 17), the PostgreSQL extension package containing pgcrypto, and the PostgreSQL JDBC driver. On Debian-based systems these are typically available via the following packages.

```sh
sudo apt install default-jdk postgresql postgresql-contrib libpostgresql-jdbc-java
```

From the project root as a regular user with a graphical desktop, run

```sh
./demo.sh
```

This creates a separate, temporary cluster in a private directory. Only loopback TCP on port 55432 and a private Unix socket are used. The demo loads the four project scripts as needed, checks the seed, and compiles and starts the application. **Closing it discards demo changes.** The installer does not touch your existing school database. To use another port run `SCHOOL_PORT=55433 ./demo.sh`. If ZIP extraction drops executable flags, first run `chmod +x demo.sh run.sh tests/headless.sh`.

The default driver location is `/usr/share/java/postgresql.jar`. A driver under `lib/` or the local Ghidra BSim directory is also detected. Set `PGJDBC_JAR` to an absolute driver path to override this. Download a JDBC 4.2 driver from [pgJDBC](https://jdbc.postgresql.org/download/) if needed. No jar or PostgreSQL data directory is distributed.

| Username | Demo password | Access |
|---|---|---|
| admin_sys | admin123 | All academic screens and reports. Edits courses, enrollments, practical work, rooms and grades. |
| t_belayadi | teacher123 | Course results for assigned modules only. |
| s_ahmed | student123 | Personal course results and semester GPA only. |

Only these three logins are provisioned. The remaining profiles have randomly generated bcrypt hashes. These published credentials are for a disposable teaching cluster with sample data. Do not expose them to a network or use them for real records.

## Persistent installation

Use a **fresh, dedicated teaching cluster**. PostgreSQL roles are cluster-wide. The installer needs role creation, database creation and extension privileges. The security script fails on existing role names to avoid changing unrelated logins. Run each step once as the installer, replacing `postgres` with your PostgreSQL installer account when necessary. Enable local password authentication with SCRAM.

```sh
createdb -U postgres school_db
psql -X -U postgres -d school_db -v ON_ERROR_STOP=1 -f schema.sql -f seed.sql -f security_roles.sql
psql -X -U postgres -d school_db -v ON_ERROR_STOP=1 -f tests/check.sql -f queries.sql
./run.sh
```

The JDBC URL defaults to `jdbc:postgresql://127.0.0.1:5432/school_db`. Override with `SCHOOL_DB_URL` if needed. Keep credentials out of the URL. Use the short application names in the table. The login code supplies the PostgreSQL prefix `enscs_`. The two stored password verifiers must correspond to the same password. When rotating credentials update both the role and the matching bcrypt hash as installer.

The original Git repository's `school_db_backup.sql` is a historical dump. Do not restore it over the scripts above. The submission ZIP intentionally omits that dump.

### Manual Java launch on Windows PowerShell

Run the persistent SQL setup first. Put a PostgreSQL JDBC driver at `lib\postgresql.jar` and run from the project root so the dashboard can find `queries.sql`.

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 --release 17 -d build gui/enscs/*.java gui/enscs/ui/*.java
java -cp "build;lib/postgresql.jar" enscs.SchoolApp
```

## Integrate with another Java project

Add `gui/` as a Java source root in the host application, or compile a single JAR from the repository root. The JAR keeps PostgreSQL credentials and the report file outside the compiled classes.

```sh
mkdir -p build/classes
javac -encoding UTF-8 --release 17 -d build/classes gui/enscs/*.java gui/enscs/ui/*.java
jar --create --file build/enscs-school.jar --main-class enscs.SchoolApp -C build/classes enscs
```

Put the JAR and the PostgreSQL JDBC driver on the host classpath. With `SCHOOL_DB_URL` set as described above, use this call from a method that handles or declares `IOException`. Supply the path to the trusted report file, relative to the host working directory or absolute.

```java
import enscs.SchoolApp;
import java.io.IOException;
import java.nio.file.Path;

public class SchoolModule {
    public void open(Path schoolProject) throws IOException {
        SchoolApp.launch(schoolProject.resolve("queries.sql"));
    }
}
```

Each call opens an independent window on Swing's event dispatch thread. Closing the window releases its connection and leaves the host JVM running. The application needs a graphical desktop. It uses Java 17, Swing and Java2D for all screens, charts, icons and translucent surfaces. A modular host needs `java.desktop` and `java.sql`.

| Class or package | Responsibility |
|---|---|
| `enscs.SchoolApp` | Public launcher, session lifetime, background database operations and UI event handling |
| `enscs.SchoolDb` and `enscs.Catalog` | JDBC connection, prepared statements, page definitions, field metadata and role-specific queries |
| `enscs.Workspace`, `enscs.RecordsView` and `enscs.Editor` | Role navigation, table interactions, form creation and input validation |
| `enscs.OverviewData` and `enscs.Overview` | Dashboard data and its visual presentation |
| `enscs.ui` | Reusable glass panels, controls, vector symbols and sign-in view |

## How to use the application

The main tabs and buttons animate briefly. The mouse wheel scrolls smoothly and precision trackpads move the viewport directly. To turn off the extra motion, launch with `JAVA_TOOL_OPTIONS=-Denscs.reduceMotion=true ./demo.sh` or pass `-Denscs.reduceMotion=true` to Java.

- Administrators start on **Overview**. Click a count to open its records. The arrows on the cards lead to Course results, Grades or Timetable. Use the day arrows to browse the weekly schedule. The refresh icon reloads the data.
- The chart shows the six courses with the most graded enrollments, using the mean of their weighted course averages across all years. Ruby marks the highest mean shown. The pass rate counts all course results of at least 10 out of 20. Recent grades are the four latest grading dates in the data, including future dates in the demonstration seed.
- Open **People → Students**, search for an ID or name, select a level, or click a column heading to sort. Students and teachers are read-only directories.
- Under **Academics**, open Courses, Enrollments, Practical work or Rooms. For the gradebook open **Results → Grades**. Choose Add, or select a row to edit or delete. Double-clicking an editable row opens its form. Deleting a referenced record is blocked. Use YYYY-MM-DD for dates.
- For a TP mark choose an enrollment and a practical in the same course. For all other marks choose None for the practical. Grades range from 0 through 20. Weights are greater than 0 and at most 1. Both allow two decimal places.
- Course results and Semester GPA read the two challenge views directly. Unmarked enrollments are pending. A partial average uses only recorded weights. Changing a course coefficient affects every year using that course.
- Open **Reports** to choose a report. Selection runs the statement. Run report refreshes it. Search and filters apply to the current results only. Treat the packaged `queries.sql` as trusted application code.
- Use the sign-out icon next to your username before switching roles. A separate connection is opened for each account.

## Tests

Run these against an isolated seed as a regular OS user.

```sh
./tests/headless.sh
./demo.sh --test
```

The first command requires PostgreSQL binaries and a JDK only. It runs a fresh standalone backend, loads the schema, seed and permissions, checks invalid data and role visibility, executes all eight reports, prepares the Java catalogue's SQL and exercises its five write paths. It checks rapid page changes and scrolling, then regenerates the PNG files in docs using Swing panels and seed exports. The transaction fixtures assume the original seed order. The second command opens a real loopback JDBC connection with each demo login and rolls back its changes. It requires a driver and permission to open local sockets.

The SQL and headless Swing checks passed during development. The development sandbox denied server sockets. Run the live JDBC test and the desktop demo before presenting. If login fails, confirm the correct database, port, role script and password authentication. If you see a connection error after stopping the server, sign out and reconnect.

## Project contents

| Path | Purpose |
|---|---|
| schema.sql | Ten tables, checks, indexes, referential actions, TP triggers and weighted result views |
| seed.sql | 41 accounts, 20 students, 20 teachers, 20 departments, 21 courses, 50 enrollments, 23 practicals, 56 marks, 20 rooms and 25 sessions |
| queries.sql | Eight named reports using joins, aggregation, HAVING and subqueries |
| security_roles.sql | Three group roles and logins, grants, revocations, scoped views and login function |
| gui/ | Swing screens, SQL catalogue and JDBC operations |
| tests/ | Database assertions, prepared SQL transactions, offscreen rendering and live JDBC integration test |
| docs/ENSCS_Report.pdf | Eight-page technical report with diagram and rendered screens |
| docs/erd.tex, docs/report.tex | Editable TikZ and LaTeX sources. Run pdflatex on report.tex from docs with Source Sans Pro, TikZ and standard LaTeX packages installed. |
| docs/DEFENSE.md | Suggested demonstration and expected results |

The interface uses ruby, emerald and off-white with rounded cards inspired by [Nixtio](https://dribbble.com/shots/26157604-Nixtio-Smart-HR-Employee-Dashboard-UI). The reflective widget edges draw on [Fina](https://dribbble.com/shots/26395181-Fina-Marketing-team-dashboard-SaaS-B2B). Java2D paints the visuals locally.

## Submission

Run `java PackageProject.java 4` to create `Group4_Topic1_DB.zip` for group 4, substituting the correct group. Topic 1 is the first option under section 2.1. Confirm the naming used by your class. Add the team members to the report's team line before the final submission. The archive excludes the original backup, compiled classes, logs, drivers and Git history.
