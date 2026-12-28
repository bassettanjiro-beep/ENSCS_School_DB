-- Local teaching cluster only. These three published logins are intentionally disposable.
-- Run once as the installer. Existing roles cause an atomic failure, never a password reset.
BEGIN;
SET LOCAL password_encryption = 'scram-sha-256';
CREATE ROLE enscs_admin NOLOGIN;
CREATE ROLE enscs_teacher NOLOGIN;
CREATE ROLE enscs_student NOLOGIN;
CREATE ROLE enscs_admin_sys LOGIN PASSWORD 'admin123' IN ROLE enscs_admin;
CREATE ROLE enscs_t_belayadi LOGIN PASSWORD 'teacher123' IN ROLE enscs_teacher;
CREATE ROLE enscs_s_ahmed LOGIN PASSWORD 'student123' IN ROLE enscs_student;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO enscs_admin,enscs_teacher,enscs_student;

-- No shared privileged connection or client-controlled identity. Pin the schema
-- and compare bcrypt inside PostgreSQL without returning a password hash.
CREATE FUNCTION public.school_login(passphrase text) RETURNS text
LANGUAGE sql SECURITY DEFINER SET search_path=pg_catalog,public,pg_temp AS $$
    SELECT u.role::text FROM public.users u
    WHERE 'enscs_' || u.username = session_user
      AND pg_has_role(session_user, ('enscs_' || lower(u.role))::name, 'MEMBER')
      AND u.password_hash=public.crypt(passphrase,u.password_hash)
$$;
REVOKE ALL ON FUNCTION school_login(text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION school_login(text) TO enscs_admin,enscs_teacher,enscs_student;

GRANT SELECT ON departments,students,teachers,courses,rooms,practical_works,
    grades,enrollments,schedules,v_student_course_averages,v_student_semester_gpa TO enscs_admin;
GRANT INSERT,UPDATE,DELETE ON rooms,courses,practical_works,grades,enrollments TO enscs_admin;
GRANT USAGE ON SEQUENCE rooms_room_id_seq,courses_course_id_seq,practical_works_pw_id_seq,
    grades_grade_id_seq,enrollments_enrollment_id_seq TO enscs_admin;

-- Restricted roles never receive direct access to global averages or base tables.
CREATE VIEW my_results WITH (security_barrier=true) AS
SELECT a.* FROM v_student_course_averages a
JOIN students s USING(student_id) JOIN users u ON u.user_id=s.user_id
WHERE 'enscs_'||u.username=session_user AND u.role='STUDENT';
CREATE VIEW my_gpa WITH (security_barrier=true) AS
SELECT g.* FROM v_student_semester_gpa g
JOIN students s USING(student_id) JOIN users u ON u.user_id=s.user_id
WHERE 'enscs_'||u.username=session_user AND u.role='STUDENT';
CREATE VIEW teaching_results WITH (security_barrier=true) AS
SELECT a.* FROM v_student_course_averages a
JOIN courses c USING(course_id) JOIN teachers t USING(teacher_id)
JOIN users u ON u.user_id=t.user_id
WHERE 'enscs_'||u.username=session_user AND u.role='TEACHER';
GRANT SELECT ON my_results,my_gpa TO enscs_student;
GRANT SELECT ON teaching_results TO enscs_teacher;
COMMIT;
