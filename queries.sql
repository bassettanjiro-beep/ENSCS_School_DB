-- report: Course performance
SELECT a.academic_year, a.course_code, a.course_title, count(*) AS graded,
       round(avg(a.course_average),2) AS mean,
       count(*) FILTER (WHERE a.course_average>=10) AS passed
FROM v_student_course_averages a
GROUP BY a.academic_year,a.course_code,a.course_title
HAVING count(*)>=2 ORDER BY a.academic_year DESC,mean DESC,a.course_code;

-- report: Students below 10
SELECT student_name, registration_num, academic_year, semester,
       count(*) AS courses_below_10, min(course_average) AS lowest_mark
FROM v_student_course_averages WHERE course_average<10
GROUP BY student_id,student_name,registration_num,academic_year,semester
ORDER BY academic_year DESC,lowest_mark,student_name;

-- report: Teaching load
SELECT t.first_name||' '||t.last_name AS teacher, d.dept_name AS department,
       count(c.course_id) AS courses, coalesce(sum(c.coefficient),0) AS total_coefficient
FROM teachers t JOIN departments d USING(department_id)
LEFT JOIN courses c USING(teacher_id)
GROUP BY t.teacher_id,d.dept_name ORDER BY total_coefficient DESC,teacher;

-- report: Pending grades
SELECT e.academic_year,c.course_code,c.title,count(*) AS awaiting_first_mark
FROM enrollments e JOIN courses c USING(course_id)
WHERE NOT EXISTS (SELECT 1 FROM grades g WHERE g.enrollment_id=e.enrollment_id)
GROUP BY e.academic_year,c.course_id ORDER BY awaiting_first_mark DESC,c.course_code;

-- report: Above semester mean
SELECT g.student_name,g.academic_year,g.semester,g.semester_gpa,
       round(m.cohort_mean,2) AS cohort_mean
FROM v_student_semester_gpa g JOIN (
    SELECT academic_year,semester,avg(semester_gpa) AS cohort_mean
    FROM v_student_semester_gpa GROUP BY academic_year,semester
) m USING (academic_year,semester)
WHERE g.semester_gpa>m.cohort_mean
ORDER BY g.academic_year DESC,g.semester,g.semester_gpa DESC,g.student_name;

-- report: Room usage
SELECT r.building,r.room_no,r.capacity,count(s.schedule_id) AS sessions,
       round(coalesce(sum(extract(epoch FROM s.end_time-s.start_time)),0)/3600,2) AS weekly_hours
FROM rooms r LEFT JOIN schedules s USING(room_id)
GROUP BY r.room_id ORDER BY weekly_hours DESC,r.building,r.room_no;

-- report: Practical work results
SELECT c.course_code,p.title,p.due_date,count(g.grade_id) AS marked,
       round(avg(g.grade),2) AS mean, max(g.grade) AS highest
FROM practical_works p JOIN courses c USING(course_id) LEFT JOIN grades g USING(pw_id)
GROUP BY p.pw_id,c.course_code ORDER BY marked DESC,p.title;

-- report: Enrollment by department
SELECT e.academic_year,d.dept_name AS department,count(DISTINCT e.student_id) AS students,
       count(*) AS enrollments,sum(c.coefficient) AS enrolled_weight
FROM departments d JOIN courses c USING(department_id) JOIN enrollments e USING(course_id)
GROUP BY e.academic_year,d.department_id ORDER BY e.academic_year DESC,enrollments DESC,department;
