-- Execute the exact statements emitted by Verify for each editable page.
-- check.sql consumed one sequence number for rooms and enrollments.
BEGIN;
SET SESSION AUTHORIZATION enscs_admin_sys;
EXECUTE q6_2('Z','TD-1',30);
EXECUTE q6_1(22);
EXECUTE q6_3('Z','TD-1',35,22);
EXECUTE q3_2('DEMO','Demo',1,1,'S1',3,NULL);
EXECUTE q3_1(22);
EXECUTE q3_3('DEMO','Demo class',1,1,'S1',3,NULL,22);
EXECUTE q5_2(22,1,'Assignment','2026-10-02',NULL);
EXECUTE q5_1(24);
EXECUTE q5_3(22,1,'Assignment 1','2026-10-02',NULL,24);
EXECUTE q4_2(1,22,'2026-2027','2026-09-01');
EXECUTE q4_1(52);
EXECUTE q4_3(1,22,'2026-2027','2026-09-02',52);
EXECUTE q8_2(52,'TP',24,17,1,'2026-10-03');
EXECUTE q8_1(57);
EXECUTE q8_3(52,'TP',24,19,1,'2026-10-03',57);
SELECT grade AS updated_grade FROM grades WHERE grade_id=57;
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM rooms WHERE capacity=35 AND building='Z')
        OR NOT EXISTS (SELECT FROM enrollments WHERE enrolled_at='2026-09-02')
        OR NOT EXISTS (SELECT FROM courses WHERE title='Demo class')
        OR NOT EXISTS (SELECT FROM practical_works WHERE title='Assignment 1') THEN
        RAISE EXCEPTION 'Edit not saved';
    END IF;
END $$;
EXECUTE q8_4(57);
EXECUTE q4_4(52);
EXECUTE q5_4(24);
EXECUTE q3_4(22);
EXECUTE q6_4(22);
DO $$
BEGIN
    IF EXISTS (SELECT FROM grades WHERE grade_id=57) OR EXISTS (SELECT FROM rooms WHERE building='Z')
        OR EXISTS (SELECT FROM courses WHERE course_code='DEMO') THEN
        RAISE EXCEPTION 'Delete failed';
    END IF;
END $$;
ROLLBACK;
