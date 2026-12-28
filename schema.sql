-- ENSCS 2.1 • install once in a fresh, dedicated PostgreSQL database.
BEGIN;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE users (
    user_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username varchar(50) NOT NULL UNIQUE CHECK (username ~ '^[a-z][a-z0-9_]*$'),
    email varchar(100) NOT NULL UNIQUE CHECK (email LIKE '_%@_%._%'),
    password_hash text NOT NULL CHECK (password_hash LIKE '$2%' AND length(password_hash)=60),
    role varchar(15) NOT NULL CHECK (role IN ('ADMIN','TEACHER','STUDENT')),
    created_at timestamptz NOT NULL DEFAULT current_timestamp
);
CREATE TABLE departments (
    department_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dept_name varchar(100) NOT NULL UNIQUE CHECK (btrim(dept_name)<>'')
);
CREATE TABLE teachers (
    teacher_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id integer NOT NULL UNIQUE REFERENCES users ON UPDATE CASCADE ON DELETE RESTRICT,
    department_id integer NOT NULL REFERENCES departments ON UPDATE CASCADE ON DELETE RESTRICT,
    first_name varchar(50) NOT NULL, last_name varchar(50) NOT NULL,
    rank varchar(20) NOT NULL CHECK (rank IN ('Substitute','MCB','MCA','PROF')),
    phone varchar(20)
);
CREATE TABLE students (
    student_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id integer NOT NULL UNIQUE REFERENCES users ON UPDATE CASCADE ON DELETE RESTRICT,
    department_id integer NOT NULL REFERENCES departments ON UPDATE CASCADE ON DELETE RESTRICT,
    registration_num varchar(30) NOT NULL UNIQUE,
    first_name varchar(50) NOT NULL, last_name varchar(50) NOT NULL,
    dob date NOT NULL,
    academic_level varchar(10) NOT NULL CHECK (academic_level IN ('1CP','2CP','1CS','2CS','3CS')),
    phone varchar(20), city varchar(50)
);
CREATE TABLE rooms (
    room_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    building varchar(10) NOT NULL CHECK (btrim(building)<>''),
    room_no varchar(15) NOT NULL CHECK (btrim(room_no)<>''),
    capacity integer NOT NULL CHECK (capacity>1),
    UNIQUE (building,room_no)
);
CREATE TABLE courses (
    course_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    department_id integer NOT NULL REFERENCES departments ON UPDATE CASCADE ON DELETE RESTRICT,
    teacher_id integer NOT NULL REFERENCES teachers ON UPDATE CASCADE ON DELETE RESTRICT,
    course_code varchar(20) NOT NULL UNIQUE CHECK (btrim(course_code)<>''),
    title varchar(100) NOT NULL CHECK (btrim(title)<>''),
    description text,
    semester varchar(5) NOT NULL CHECK (semester IN ('S1','S2')),
    coefficient numeric(4,2) NOT NULL CHECK (coefficient>0 AND coefficient<100)
);
CREATE TABLE practical_works (
    pw_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id integer NOT NULL REFERENCES courses ON UPDATE CASCADE ON DELETE RESTRICT,
    teacher_id integer NOT NULL REFERENCES teachers ON UPDATE CASCADE ON DELETE RESTRICT,
    title varchar(120) NOT NULL CHECK (btrim(title)<>''),
    description text, due_date date NOT NULL,
    UNIQUE (course_id,title)
);
CREATE TABLE enrollments (
    enrollment_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id integer NOT NULL REFERENCES students ON UPDATE CASCADE ON DELETE RESTRICT,
    course_id integer NOT NULL REFERENCES courses ON UPDATE CASCADE ON DELETE RESTRICT,
    academic_year varchar(9) NOT NULL CHECK (
        academic_year ~ '^[0-9]{4}-[0-9]{4}$' AND
        right(academic_year,4)::int = left(academic_year,4)::int + 1),
    enrolled_at date NOT NULL DEFAULT current_date,
    UNIQUE (student_id,course_id,academic_year)
);
CREATE TABLE grades (
    grade_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id integer NOT NULL REFERENCES enrollments ON UPDATE CASCADE ON DELETE RESTRICT,
    pw_id integer REFERENCES practical_works ON UPDATE CASCADE ON DELETE RESTRICT,
    assessment_type varchar(15) NOT NULL CHECK (assessment_type IN ('EXAM','MIDTERM','TP','TD','QUIZ')),
    grade numeric NOT NULL CONSTRAINT ck_grades_range CHECK (grade BETWEEN 0 AND 20 AND grade=round(grade,2)),
    weight numeric NOT NULL CHECK (weight>0 AND weight<=1 AND weight=round(weight,2)),
    graded_at date NOT NULL DEFAULT current_date,
    CHECK ((assessment_type='TP') = (pw_id IS NOT NULL)),
    UNIQUE (enrollment_id,pw_id)
);
CREATE TABLE schedules (
    schedule_id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id integer NOT NULL REFERENCES courses ON UPDATE CASCADE ON DELETE RESTRICT,
    teacher_id integer NOT NULL REFERENCES teachers ON UPDATE CASCADE ON DELETE RESTRICT,
    room_id integer NOT NULL REFERENCES rooms ON UPDATE CASCADE ON DELETE RESTRICT,
    day_of_week varchar(10) NOT NULL CHECK (day_of_week IN
        ('Saturday','Sunday','Monday','Tuesday','Wednesday','Thursday')),
    start_time time NOT NULL, end_time time NOT NULL CHECK (end_time>start_time),
    session_type varchar(15) NOT NULL CHECK (session_type IN ('LECTURE','TD','TP')),
    UNIQUE (room_id,day_of_week,start_time),
    UNIQUE (teacher_id,day_of_week,start_time)
);
CREATE INDEX ON enrollments(course_id);
CREATE INDEX ON courses(teacher_id);
CREATE INDEX ON grades(pw_id);
CREATE INDEX ON schedules(course_id);

-- A grade must refer to a TP in the same course as its enrollment.
-- Lock both parent rows so concurrent edits cannot move a referenced TP.
CREATE FUNCTION check_tp_course() RETURNS trigger LANGUAGE plpgsql SET search_path=pg_catalog,public AS $$
BEGIN
    PERFORM 1 FROM enrollments e JOIN practical_works p ON p.course_id=e.course_id
    WHERE e.enrollment_id=NEW.enrollment_id AND p.pw_id=NEW.pw_id FOR SHARE OF e,p;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Choose a practical in the enrolled course' USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER tp_course BEFORE INSERT OR UPDATE ON grades FOR EACH ROW
    WHEN (NEW.pw_id IS NOT NULL) EXECUTE FUNCTION check_tp_course();

CREATE FUNCTION protect_graded_course() RETURNS trigger LANGUAGE plpgsql SET search_path=pg_catalog,public AS $$
BEGIN
    IF TG_TABLE_NAME='practical_works' THEN
        PERFORM 1 FROM grades WHERE pw_id=OLD.pw_id;
    ELSE
        PERFORM 1 FROM grades WHERE enrollment_id=OLD.enrollment_id;
    END IF;
    IF FOUND THEN
        RAISE EXCEPTION 'Cannot move a graded record to another course' USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER keep_practical BEFORE UPDATE OF course_id ON practical_works FOR EACH ROW
    WHEN (OLD.course_id<>NEW.course_id) EXECUTE FUNCTION protect_graded_course();
CREATE TRIGGER keep_enrollment BEFORE UPDATE OF course_id ON enrollments FOR EACH ROW
    WHEN (OLD.course_id<>NEW.course_id) EXECUTE FUNCTION protect_graded_course();

-- Retain the original view columns and rounding policy. Ungraded courses are pending.
CREATE VIEW v_student_course_averages AS
SELECT s.student_id,s.registration_num,s.first_name||' '||s.last_name AS student_name,
       c.course_id,c.course_code,c.title AS course_title,c.semester,c.coefficient,e.academic_year,
       round(sum(g.grade*g.weight)/sum(g.weight),2) AS course_average
FROM enrollments e JOIN students s USING(student_id)
JOIN courses c USING(course_id) JOIN grades g USING(enrollment_id)
GROUP BY s.student_id,c.course_id,e.academic_year;

CREATE VIEW v_student_semester_gpa AS
SELECT student_id,registration_num,student_name,academic_year,semester,
       count(*) AS courses_graded,
       round(sum(course_average*coefficient)/sum(coefficient),2) AS semester_gpa
FROM v_student_course_averages
GROUP BY student_id,registration_num,student_name,academic_year,semester;
COMMIT;
