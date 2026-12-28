# Suggested 12-minute demonstration

Each teammate should explain part of the system and be ready to trace one grade through both views.

| Time | Demonstration |
|---|---|
| 0–2 min | Show the ER diagram. Explain why academic year participates in the enrollment key and why an assessment refers to an enrollment. |
| 2–4 min | Sign in as admin_sys. Click the Students count on Overview and search for Ahmed. Open Academics → Rooms. Create an unused room, edit its capacity, refresh and delete it. Try deleting an assigned room and explain why PostgreSQL refuses. |
| 4–6 min | In Results → Grades, choose Ahmed's DB201 exam in 2026–2027. Try 21 to demonstrate the range constraint. Cancel the editor. Show the course average of 16.60 and semester result of 16.05. |
| 6–8 min | In Reports, run Course performance, Pending grades and Above semester mean. Explain HAVING, NOT EXISTS and the cohort subquery. |
| 8–10 min | Sign in as s_ahmed and t_belayadi. Contrast the rows visible to each. Explain the session-based filters and the lack of direct access to grades. |
| 10–12 min | Execute the SQL below, show the rollback and answer questions about weighting, constraints and permissions. |

Use a persistent teaching installation for the SQL console alongside the desktop. Connect with the administrator demo login and provide its password at the prompt.

```sh
psql -h 127.0.0.1 -U enscs_admin_sys -d school_db
```

```sql
SELECT course_code, course_average
FROM v_student_course_averages
WHERE registration_num='2026CS001' AND academic_year='2026-2027'
ORDER BY course_code;

SELECT academic_year, semester, semester_gpa
FROM v_student_semester_gpa
WHERE registration_num='2026CS001' ORDER BY academic_year;

BEGIN;
UPDATE grades SET grade=20 WHERE grade_id=2;
SELECT course_average FROM v_student_course_averages
WHERE student_id=1 AND course_id=1 AND academic_year='2026-2027';
ROLLBACK;
```

The temporary exam change gives 19.00. Refresh after rollback to see 16.60 again. For a trigger demonstration run the following statement on the original seed. It should fail because practical 3 belongs to NET202.

```sql
UPDATE grades SET pw_id=3 WHERE grade_id=1;
```

An incomplete course contributes its current weighted mean. An entirely ungraded course has no result yet. The dashboard's pass threshold of 10 is a reporting convention. Schedules prevent identical start times for a room or teacher, but do not check every partial overlap.
