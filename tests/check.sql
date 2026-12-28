-- Run on the fresh demonstration database as installer. Test changes roll back.
BEGIN;
DO $$
DECLARE n int; item text;
BEGIN
  FOREACH item IN ARRAY ARRAY['users','departments','teachers','students','rooms',
      'courses','practical_works','enrollments','grades','schedules'] LOOP
    EXECUTE format('SELECT count(*) FROM %I',item) INTO n;
    IF n<20 THEN RAISE EXCEPTION 'Insufficient rows in %',item; END IF;
  END LOOP;
  IF (SELECT course_average FROM v_student_course_averages WHERE student_id=1
      AND course_id=1 AND academic_year='2026-2027') IS DISTINCT FROM 16.60 OR
     (SELECT semester_gpa FROM v_student_semester_gpa WHERE student_id=1
      AND academic_year='2026-2027' AND semester='S1') IS DISTINCT FROM 16.05 OR
     (SELECT semester_gpa FROM v_student_semester_gpa WHERE student_id=1
      AND academic_year='2025-2026') IS DISTINCT FROM 9.00 THEN
    RAISE EXCEPTION 'Average or year separation failed';
  END IF;
  IF EXISTS (SELECT FROM v_student_course_averages WHERE course_id=7) THEN
    RAISE EXCEPTION 'Ungraded courses included';
  END IF;
END $$;

SET SESSION AUTHORIZATION enscs_admin_sys;
DO $$
DECLARE k int; bad numeric;
BEGIN
  IF school_login('admin123') IS DISTINCT FROM 'ADMIN' OR school_login('invalid') IS NOT NULL THEN
    RAISE EXCEPTION 'Login failed';
  END IF;
  FOREACH bad IN ARRAY ARRAY[-0.01,20.001,21] LOOP
    BEGIN
      UPDATE grades SET grade=bad WHERE grade_id=1;
      RAISE EXCEPTION 'Accepted invalid grade %',bad;
    EXCEPTION WHEN check_violation THEN NULL; END;
  END LOOP;
  UPDATE grades SET grade=0 WHERE grade_id=1;
  UPDATE grades SET grade=20 WHERE grade_id=2;
  IF (SELECT course_average FROM v_student_course_averages WHERE student_id=1
      AND course_id=1 AND academic_year='2026-2027') IS DISTINCT FROM 12.00 THEN
    RAISE EXCEPTION 'Boundary grades or recalculation failed';
  END IF;
  BEGIN
    UPDATE grades SET pw_id=3 WHERE grade_id=1;
    RAISE EXCEPTION 'Accepted mismatched TP';
  EXCEPTION WHEN check_violation THEN NULL; END;
  BEGIN
    UPDATE practical_works SET course_id=2 WHERE pw_id=1;
    RAISE EXCEPTION 'Moved a graded TP';
  EXCEPTION WHEN check_violation THEN NULL; END;
  BEGIN
    INSERT INTO enrollments(student_id,course_id,academic_year) VALUES (1,1,'2026-2027');
    RAISE EXCEPTION 'Duplicate enrollment accepted';
  EXCEPTION WHEN unique_violation THEN NULL; END;
  BEGIN
    DELETE FROM rooms WHERE room_id=1;
    RAISE EXCEPTION 'Deleted assigned room';
  -- PostgreSQL 18 introduced a distinct SQLSTATE for ON DELETE RESTRICT.
  EXCEPTION WHEN foreign_key_violation OR restrict_violation THEN NULL; END;
  INSERT INTO rooms(building,room_no,capacity) VALUES('Z','Test',30) RETURNING room_id INTO k;
  UPDATE rooms SET capacity=35 WHERE room_id=k;
  DELETE FROM rooms WHERE room_id=k AND capacity=35;
  IF NOT FOUND THEN RAISE EXCEPTION 'Room CRUD failed'; END IF;
END $$;
RESET SESSION AUTHORIZATION;
SET SESSION AUTHORIZATION enscs_s_ahmed;
DO $$
BEGIN
  IF school_login('student123') IS DISTINCT FROM 'STUDENT' OR (SELECT count(*) FROM my_results)<>4
     OR EXISTS (SELECT FROM my_results WHERE student_id<>1)
     OR (SELECT count(*) FROM my_gpa)<>2 OR EXISTS (SELECT FROM my_gpa WHERE student_id<>1)
     OR has_table_privilege(current_user,'grades','SELECT,UPDATE')
     OR has_table_privilege(current_user,'v_student_semester_gpa','SELECT')
     OR has_table_privilege(current_user,'users','SELECT') THEN
    RAISE EXCEPTION 'Student permissions failed';
  END IF;
END $$;
RESET SESSION AUTHORIZATION;
SET SESSION AUTHORIZATION enscs_t_belayadi;
DO $$
BEGIN
  IF school_login('teacher123') IS DISTINCT FROM 'TEACHER' OR NOT EXISTS (SELECT FROM teaching_results)
     OR EXISTS (SELECT FROM teaching_results WHERE course_id NOT IN (1,6))
     OR has_table_privilege(current_user,'grades','SELECT,UPDATE')
     OR has_table_privilege(current_user,'my_gpa','SELECT') THEN
    RAISE EXCEPTION 'Teacher permissions failed';
  END IF;
END $$;
RESET SESSION AUTHORIZATION;
ROLLBACK;
