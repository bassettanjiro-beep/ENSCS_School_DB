--
-- PostgreSQL database dump
--

\restrict QuQnybdp57hBVwnGszmgIzp7dERDR0wOoUHgHc8vDz2z91ayROHdD6GKm0aj9Nf

-- Dumped from database version 19.0
-- Dumped by pg_dump version 19.0

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: courses; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.courses (
    course_id integer NOT NULL,
    department_id integer NOT NULL,
    teacher_id integer NOT NULL,
    course_code character varying(20) NOT NULL,
    title character varying(100) NOT NULL,
    description text,
    semester character varying(5) NOT NULL,
    coefficient numeric(4,2) NOT NULL,
    CONSTRAINT ck_courses_coeff CHECK ((coefficient > (0)::numeric)),
    CONSTRAINT ck_courses_semester CHECK (((semester)::text = ANY ((ARRAY['S1'::character varying, 'S2'::character varying])::text[])))
);


ALTER TABLE public.courses OWNER TO postgres;

--
-- Name: courses_course_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.courses_course_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.courses_course_id_seq OWNER TO postgres;

--
-- Name: courses_course_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.courses_course_id_seq OWNED BY public.courses.course_id;


--
-- Name: departments; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.departments (
    department_id integer NOT NULL,
    dept_name character varying(100) NOT NULL
);


ALTER TABLE public.departments OWNER TO postgres;

--
-- Name: departments_department_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.departments_department_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.departments_department_id_seq OWNER TO postgres;

--
-- Name: departments_department_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.departments_department_id_seq OWNED BY public.departments.department_id;


--
-- Name: enrollments; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.enrollments (
    enrollment_id integer NOT NULL,
    student_id integer NOT NULL,
    course_id integer NOT NULL,
    academic_year character varying(9) NOT NULL,
    enrolled_at date DEFAULT CURRENT_DATE NOT NULL
);


ALTER TABLE public.enrollments OWNER TO postgres;

--
-- Name: enrollments_enrollment_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.enrollments_enrollment_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.enrollments_enrollment_id_seq OWNER TO postgres;

--
-- Name: enrollments_enrollment_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.enrollments_enrollment_id_seq OWNED BY public.enrollments.enrollment_id;


--
-- Name: grades; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.grades (
    grade_id integer NOT NULL,
    enrollment_id integer NOT NULL,
    pw_id integer,
    assessment_type character varying(15) NOT NULL,
    grade numeric(5,2) NOT NULL,
    weight numeric(3,2) NOT NULL,
    graded_at date DEFAULT CURRENT_DATE NOT NULL,
    CONSTRAINT ck_grades_range CHECK (((grade >= (0)::numeric) AND (grade <= (20)::numeric))),
    CONSTRAINT ck_grades_type CHECK (((assessment_type)::text = ANY ((ARRAY['EXAM'::character varying, 'MIDTERM'::character varying, 'TP'::character varying, 'TD'::character varying])::text[]))),
    CONSTRAINT ck_grades_weight CHECK (((weight > (0)::numeric) AND (weight <= (1)::numeric)))
);


ALTER TABLE public.grades OWNER TO postgres;

--
-- Name: grades_grade_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.grades_grade_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.grades_grade_id_seq OWNER TO postgres;

--
-- Name: grades_grade_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.grades_grade_id_seq OWNED BY public.grades.grade_id;


--
-- Name: practical_works; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.practical_works (
    pw_id integer NOT NULL,
    course_id integer NOT NULL,
    teacher_id integer NOT NULL,
    title character varying(120) NOT NULL,
    description text,
    due_date date NOT NULL
);


ALTER TABLE public.practical_works OWNER TO postgres;

--
-- Name: practical_works_pw_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.practical_works_pw_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.practical_works_pw_id_seq OWNER TO postgres;

--
-- Name: practical_works_pw_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.practical_works_pw_id_seq OWNED BY public.practical_works.pw_id;


--
-- Name: rooms; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.rooms (
    room_id integer NOT NULL,
    building character varying(10) NOT NULL,
    room_no character varying(15) NOT NULL,
    capacity integer NOT NULL,
    CONSTRAINT ck_rooms_capacity CHECK ((capacity > 1))
);


ALTER TABLE public.rooms OWNER TO postgres;

--
-- Name: rooms_room_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.rooms_room_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.rooms_room_id_seq OWNER TO postgres;

--
-- Name: rooms_room_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.rooms_room_id_seq OWNED BY public.rooms.room_id;


--
-- Name: schedules; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.schedules (
    schedule_id integer NOT NULL,
    course_id integer NOT NULL,
    teacher_id integer NOT NULL,
    room_id integer NOT NULL,
    day_of_week character varying(10) NOT NULL,
    start_time time without time zone NOT NULL,
    end_time time without time zone NOT NULL,
    session_type character varying(15) NOT NULL,
    CONSTRAINT ck_schedules_day CHECK (((day_of_week)::text = ANY ((ARRAY['Sunday'::character varying, 'Monday'::character varying, 'Tuesday'::character varying, 'Wednesday'::character varying, 'Thursday'::character varying, 'Saturday'::character varying])::text[]))),
    CONSTRAINT ck_schedules_time CHECK ((start_time < end_time)),
    CONSTRAINT ck_schedules_type CHECK (((session_type)::text = ANY ((ARRAY['LECTURE'::character varying, 'TD'::character varying, 'TP'::character varying])::text[])))
);


ALTER TABLE public.schedules OWNER TO postgres;

--
-- Name: schedules_schedule_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.schedules_schedule_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.schedules_schedule_id_seq OWNER TO postgres;

--
-- Name: schedules_schedule_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.schedules_schedule_id_seq OWNED BY public.schedules.schedule_id;


--
-- Name: students; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.students (
    student_id integer NOT NULL,
    user_id integer NOT NULL,
    department_id integer NOT NULL,
    registration_num character varying(30) NOT NULL,
    first_name character varying(50) NOT NULL,
    last_name character varying(50) NOT NULL,
    dob date NOT NULL,
    academic_level character varying(10) NOT NULL,
    phone character varying(20),
    city character varying(50),
    CONSTRAINT ck_students_level CHECK (((academic_level)::text = ANY ((ARRAY['1CP'::character varying, '2CP'::character varying, '1CS'::character varying, '2CS'::character varying, '3CS'::character varying])::text[])))
);


ALTER TABLE public.students OWNER TO postgres;

--
-- Name: students_student_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.students_student_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.students_student_id_seq OWNER TO postgres;

--
-- Name: students_student_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.students_student_id_seq OWNED BY public.students.student_id;


--
-- Name: teachers; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.teachers (
    teacher_id integer NOT NULL,
    user_id integer NOT NULL,
    department_id integer NOT NULL,
    first_name character varying(50) NOT NULL,
    last_name character varying(50) NOT NULL,
    rank character varying(20) NOT NULL,
    phone character varying(20),
    CONSTRAINT ck_teachers_rank CHECK (((rank)::text = ANY ((ARRAY['Substitute'::character varying, 'MCB'::character varying, 'MCA'::character varying, 'PROF'::character varying])::text[])))
);


ALTER TABLE public.teachers OWNER TO postgres;

--
-- Name: teachers_teacher_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.teachers_teacher_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.teachers_teacher_id_seq OWNER TO postgres;

--
-- Name: teachers_teacher_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.teachers_teacher_id_seq OWNED BY public.teachers.teacher_id;


--
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    user_id integer NOT NULL,
    username character varying(50) NOT NULL,
    email character varying(100) NOT NULL,
    password_hash character varying(255) NOT NULL,
    role character varying(15) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT ck_users_role CHECK (((role)::text = ANY ((ARRAY['ADMIN'::character varying, 'TEACHER'::character varying, 'STUDENT'::character varying])::text[])))
);


ALTER TABLE public.users OWNER TO postgres;

--
-- Name: users_user_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.users_user_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.users_user_id_seq OWNER TO postgres;

--
-- Name: users_user_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.users_user_id_seq OWNED BY public.users.user_id;


--
-- Name: v_student_course_averages; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.v_student_course_averages AS
 SELECT s.student_id,
    s.registration_num,
    (((s.first_name)::text || ' '::text) || (s.last_name)::text) AS student_name,
    c.course_id,
    c.course_code,
    c.title AS course_title,
    c.semester,
    c.coefficient,
    e.academic_year,
    round((sum((g.grade * g.weight)) / NULLIF(sum(g.weight), (0)::numeric)), 2) AS course_average
   FROM (((public.enrollments e
     JOIN public.students s ON ((s.student_id = e.student_id)))
     JOIN public.courses c ON ((c.course_id = e.course_id)))
     JOIN public.grades g ON ((g.enrollment_id = e.enrollment_id)))
  GROUP BY s.student_id, s.registration_num, s.first_name, s.last_name, c.course_id, c.course_code, c.title, c.semester, c.coefficient, e.academic_year;


ALTER VIEW public.v_student_course_averages OWNER TO postgres;

--
-- Name: v_student_semester_gpa; Type: VIEW; Schema: public; Owner: postgres
--

CREATE VIEW public.v_student_semester_gpa AS
 SELECT student_id,
    registration_num,
    student_name,
    academic_year,
    semester,
    count(course_id) AS courses_graded,
    round((sum((course_average * coefficient)) / NULLIF(sum(coefficient), (0)::numeric)), 2) AS semester_gpa
   FROM public.v_student_course_averages
  GROUP BY student_id, registration_num, student_name, academic_year, semester;


ALTER VIEW public.v_student_semester_gpa OWNER TO postgres;

--
-- Name: courses course_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.courses ALTER COLUMN course_id SET DEFAULT nextval('public.courses_course_id_seq'::regclass);


--
-- Name: departments department_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.departments ALTER COLUMN department_id SET DEFAULT nextval('public.departments_department_id_seq'::regclass);


--
-- Name: enrollments enrollment_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.enrollments ALTER COLUMN enrollment_id SET DEFAULT nextval('public.enrollments_enrollment_id_seq'::regclass);


--
-- Name: grades grade_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.grades ALTER COLUMN grade_id SET DEFAULT nextval('public.grades_grade_id_seq'::regclass);


--
-- Name: practical_works pw_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.practical_works ALTER COLUMN pw_id SET DEFAULT nextval('public.practical_works_pw_id_seq'::regclass);


--
-- Name: rooms room_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.rooms ALTER COLUMN room_id SET DEFAULT nextval('public.rooms_room_id_seq'::regclass);


--
-- Name: schedules schedule_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedules ALTER COLUMN schedule_id SET DEFAULT nextval('public.schedules_schedule_id_seq'::regclass);


--
-- Name: students student_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.students ALTER COLUMN student_id SET DEFAULT nextval('public.students_student_id_seq'::regclass);


--
-- Name: teachers teacher_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.teachers ALTER COLUMN teacher_id SET DEFAULT nextval('public.teachers_teacher_id_seq'::regclass);


--
-- Name: users user_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users ALTER COLUMN user_id SET DEFAULT nextval('public.users_user_id_seq'::regclass);


--
-- Data for Name: courses; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.courses (course_id, department_id, teacher_id, course_code, title, description, semester, coefficient) FROM stdin;
1	1	1	DB101	Introduction to Databases	ER modeling, Relational Model, 3NF, SQL & PostgreSQL	S1	4.00
2	1	2	SEC101	Cybersecurity Fundamentals	CIA triad, threat modeling, access control	S1	4.00
3	3	3	NET101	Computer Networks I	OSI & TCP/IP models, routing, switching	S1	3.00
4	2	4	ALG101	Algorithms & Data Structures	Trees, graphs, sorting, complexity analysis	S1	4.00
5	3	5	OS101	Operating Systems	Processes, threads, scheduling, Linux internals	S1	3.00
6	5	6	MTH101	Discrete Mathematics	Logic, sets, relations, combinatorics, graph theory	S1	3.00
7	2	7	ARC101	Computer Architecture	CPU pipeline, memory hierarchy, assembly basics	S1	2.00
8	2	8	PRG101	C Programming	Pointers, dynamic memory, file I/O	S1	4.00
9	2	9	OOP201	Object-Oriented Programming	Java OOP, design patterns, JDBC, JavaFX	S2	4.00
10	1	10	CRY201	Applied Cryptography	AES, RSA, hashing, digital signatures, PKI	S2	4.00
11	2	11	WEB201	Secure Web Development	HTTP, REST APIs, OWASP Top 10 mitigation	S2	3.00
12	4	12	AI201	Machine Learning Basics	Supervised learning, anomaly detection	S2	3.00
13	1	13	SEC202	System Hardening & Auditing	Linux hardening, PAM, SELinux, log auditing	S2	3.00
14	3	14	NET202	Network Security	Firewalls, VPNs, IDS/IPS, Wireshark analysis	S2	3.00
15	5	15	STA201	Probability & Statistics	Distributions, hypothesis testing, Bayes theorem	S2	2.00
16	1	1	ADB202	Advanced Database Security	RBAC, SQLi defense, triggers, transactions	S2	3.00
\.


--
-- Data for Name: departments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.departments (department_id, dept_name) FROM stdin;
1	Cybersecurity
2	Computer Science
3	Networks & Systems
4	AI & Data Science
5	Foundation Mathematics
\.


--
-- Data for Name: enrollments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.enrollments (enrollment_id, student_id, course_id, academic_year, enrolled_at) FROM stdin;
1	1	1	2026/2027	2026-09-20
2	2	1	2026/2027	2026-09-20
3	3	1	2026/2027	2026-09-20
4	4	1	2026/2027	2026-09-20
5	5	1	2026/2027	2026-09-20
6	6	1	2026/2027	2026-09-21
7	7	1	2026/2027	2026-09-21
8	8	1	2026/2027	2026-09-21
9	9	1	2026/2027	2026-09-21
10	10	1	2026/2027	2026-09-21
11	1	2	2026/2027	2026-09-20
12	2	2	2026/2027	2026-09-20
13	3	2	2026/2027	2026-09-20
14	4	2	2026/2027	2026-09-20
15	5	2	2026/2027	2026-09-20
16	6	2	2026/2027	2026-09-21
17	7	2	2026/2027	2026-09-21
18	8	2	2026/2027	2026-09-21
19	9	2	2026/2027	2026-09-21
20	10	2	2026/2027	2026-09-21
21	1	9	2026/2027	2027-02-01
22	2	9	2026/2027	2027-02-01
23	3	9	2026/2027	2027-02-01
24	4	9	2026/2027	2027-02-01
25	5	9	2026/2027	2027-02-01
26	1	10	2026/2027	2027-02-01
27	2	10	2026/2027	2027-02-01
28	3	10	2026/2027	2027-02-01
29	4	10	2026/2027	2027-02-01
30	5	10	2026/2027	2027-02-01
31	11	3	2026/2027	2026-09-22
32	12	3	2026/2027	2026-09-22
33	13	3	2026/2027	2026-09-22
34	14	3	2026/2027	2026-09-22
35	15	3	2026/2027	2026-09-22
36	16	3	2026/2027	2026-09-22
37	17	3	2026/2027	2026-09-22
38	18	3	2026/2027	2026-09-22
39	19	3	2026/2027	2026-09-22
40	20	3	2026/2027	2026-09-22
\.


--
-- Data for Name: grades; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.grades (grade_id, enrollment_id, pw_id, assessment_type, grade, weight, graded_at) FROM stdin;
1	1	\N	EXAM	16.50	0.60	2026-12-24
2	1	1	TP	18.00	0.40	2026-12-20
3	2	\N	EXAM	14.00	0.60	2026-12-24
4	2	1	TP	15.50	0.40	2026-12-20
5	3	\N	EXAM	11.50	0.60	2026-12-24
6	3	1	TP	13.00	0.40	2026-12-20
7	4	\N	EXAM	17.50	0.60	2026-12-24
8	4	1	TP	19.00	0.40	2026-12-20
9	5	\N	EXAM	9.00	0.60	2026-12-24
10	5	1	TP	12.00	0.40	2026-12-20
11	6	\N	EXAM	15.00	0.60	2026-12-24
12	6	1	TP	16.00	0.40	2026-12-20
13	7	\N	EXAM	12.50	0.60	2026-12-24
14	7	1	TP	14.00	0.40	2026-12-20
15	8	\N	EXAM	18.00	0.60	2026-12-24
16	8	1	TP	17.50	0.40	2026-12-20
17	9	\N	EXAM	8.50	0.60	2026-12-24
18	9	1	TP	10.50	0.40	2026-12-20
19	10	\N	EXAM	13.50	0.60	2026-12-24
20	10	1	TP	15.00	0.40	2026-12-20
21	11	\N	EXAM	15.00	0.60	2026-12-25
22	11	2	TP	17.00	0.40	2026-12-22
23	12	\N	EXAM	16.00	0.60	2026-12-25
24	12	2	TP	16.50	0.40	2026-12-22
25	13	\N	EXAM	10.00	0.60	2026-12-25
26	13	2	TP	12.50	0.40	2026-12-22
27	14	\N	EXAM	18.50	0.60	2026-12-25
28	14	2	TP	19.50	0.40	2026-12-22
29	15	\N	EXAM	11.00	0.60	2026-12-25
30	15	2	TP	13.50	0.40	2026-12-22
31	16	\N	EXAM	14.50	0.60	2026-12-25
32	16	2	TP	15.00	0.40	2026-12-22
33	17	\N	EXAM	13.00	0.60	2026-12-25
34	17	2	TP	14.50	0.40	2026-12-22
35	18	\N	EXAM	17.00	0.60	2026-12-25
36	18	2	TP	18.00	0.40	2026-12-22
37	19	\N	EXAM	9.50	0.60	2026-12-25
38	19	2	TP	11.00	0.40	2026-12-22
39	20	\N	EXAM	14.00	0.60	2026-12-25
40	20	2	TP	16.00	0.40	2026-12-22
41	21	\N	EXAM	17.00	0.60	2027-05-10
42	21	9	TP	18.50	0.40	2027-04-15
43	22	\N	EXAM	15.50	0.60	2027-05-10
44	22	9	TP	16.00	0.40	2027-04-15
45	23	\N	EXAM	12.00	0.60	2027-05-10
46	23	9	TP	14.00	0.40	2027-04-15
47	24	\N	EXAM	19.00	0.60	2027-05-10
48	24	9	TP	19.50	0.40	2027-04-15
49	25	\N	EXAM	10.50	0.60	2027-05-10
50	25	9	TP	13.00	0.40	2027-04-15
51	26	\N	EXAM	16.00	0.60	2027-05-12
52	26	10	TP	17.50	0.40	2027-04-20
53	27	\N	EXAM	14.50	0.60	2027-05-12
54	27	10	TP	15.00	0.40	2027-04-20
55	28	\N	EXAM	11.00	0.60	2027-05-12
56	28	10	TP	13.50	0.40	2027-04-20
57	29	\N	EXAM	18.00	0.60	2027-05-12
58	29	10	TP	18.50	0.40	2027-04-20
59	30	\N	EXAM	9.50	0.60	2027-05-12
60	30	10	TP	11.50	0.40	2027-04-20
61	31	\N	EXAM	15.50	0.60	2026-12-23
62	31	3	TP	16.50	0.40	2026-12-18
63	32	\N	EXAM	13.00	0.60	2026-12-23
64	32	3	TP	14.50	0.40	2026-12-18
65	33	\N	EXAM	16.50	0.60	2026-12-23
66	33	3	TP	17.00	0.40	2026-12-18
67	34	\N	EXAM	14.00	0.60	2026-12-23
68	34	3	TP	15.00	0.40	2026-12-18
69	35	\N	EXAM	10.50	0.60	2026-12-23
70	35	3	TP	12.00	0.40	2026-12-18
71	36	\N	EXAM	17.50	0.60	2026-12-23
72	36	3	TP	18.00	0.40	2026-12-18
73	37	\N	EXAM	12.00	0.60	2026-12-23
74	37	3	TP	13.50	0.40	2026-12-18
75	38	\N	EXAM	18.50	0.60	2026-12-23
76	38	3	TP	19.00	0.40	2026-12-18
77	39	\N	EXAM	8.00	0.60	2026-12-23
78	39	3	TP	10.00	0.40	2026-12-18
79	40	\N	EXAM	14.50	0.60	2026-12-23
80	40	3	TP	15.50	0.40	2026-12-18
\.


--
-- Data for Name: practical_works; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.practical_works (pw_id, course_id, teacher_id, title, description, due_date) FROM stdin;
1	1	1	TP1: PostgreSQL Schema & Views	Build 3NF tables, CHECK constraints, and GPA views	2026-12-20
2	2	2	TP1: RBAC & Password Hashing Lab	Implement least-privilege roles and SHA-256 hashing	2026-12-22
3	3	3	TP1: Subnetting & Packet Tracer	Configure VLANs and static routing between 3 LANs	2026-12-18
4	4	4	TP1: AVL Trees & Dijkstra in C	Implement balanced trees and shortest-path search	2026-12-15
5	5	5	TP1: Linux Process Scheduling	Write fork/exec/pipe programs in POSIX C	2026-12-19
6	6	6	TD1: Proof Techniques & Relations	Equivalence relations and induction problem set	2026-12-14
7	7	7	TP1: x86 Assembly Loops	Write basic arithmetic routines in NASM	2026-12-17
8	8	8	TP1: Dynamic Memory & Linked Lists	Zero-leak doubly linked list verified with Valgrind	2026-12-21
9	9	9	TP1: JavaFX + JDBC CRUD App	Connect desktop GUI to PostgreSQL via JDBC	2027-04-15
10	10	10	TP1: OpenSSL & AES/RSA Encryption	Encrypt/sign files and verify X.509 certificates	2027-04-20
11	11	11	TP1: Fixing SQLi & XSS Labs	Patch vulnerable web endpoints with prepared queries	2027-04-18
12	12	12	TP1: Intrusion Classifier in Python	Train scikit-learn classifier on network flow logs	2027-04-22
13	13	13	TP1: CIS Benchmark Audit	Run Lynis audit and remediate Linux misconfigs	2027-04-25
14	14	14	TP1: pfSense Firewall & Snort IDS	Write custom Snort alert rules for port scans	2027-04-28
15	15	15	TP1: Statistical Anomaly Modeling	Analyze traffic distributions using R/Python	2027-04-16
16	16	1	TP1: PostgreSQL Audit Triggers	Build PL/pgSQL DML audit logging triggers	2027-05-02
\.


--
-- Data for Name: rooms; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.rooms (room_id, building, room_no, capacity) FROM stdin;
1	A	101	40
2	A	102	40
3	A	103	35
4	A	201	50
5	A	202	50
6	B	020	30
7	B	022	35
8	B	101	45
9	B	102	45
10	B	103	30
11	C	L01	25
12	C	L02	25
13	C	L03	25
14	C	L04	25
15	C	AMP1	150
\.


--
-- Data for Name: schedules; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.schedules (schedule_id, course_id, teacher_id, room_id, day_of_week, start_time, end_time, session_type) FROM stdin;
1	1	1	1	Sunday	08:30:00	10:00:00	LECTURE
2	2	2	2	Sunday	10:15:00	11:45:00	LECTURE
3	3	3	3	Sunday	13:30:00	15:00:00	TD
4	4	4	4	Monday	08:30:00	10:00:00	LECTURE
5	5	5	5	Monday	10:15:00	11:45:00	LECTURE
6	6	6	6	Monday	13:30:00	15:00:00	TD
7	7	7	7	Tuesday	08:30:00	10:00:00	LECTURE
8	8	8	11	Tuesday	10:15:00	11:45:00	TP
9	9	9	9	Tuesday	13:30:00	15:00:00	LECTURE
10	10	10	10	Wednesday	08:30:00	10:00:00	LECTURE
11	11	11	12	Wednesday	10:15:00	11:45:00	TP
12	12	12	13	Wednesday	13:30:00	15:00:00	TP
13	13	13	14	Thursday	08:30:00	10:00:00	TP
14	14	14	11	Thursday	10:15:00	11:45:00	TP
15	15	15	15	Thursday	13:30:00	15:00:00	LECTURE
16	16	1	1	Thursday	15:15:00	16:45:00	LECTURE
\.


--
-- Data for Name: students; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.students (student_id, user_id, department_id, registration_num, first_name, last_name, dob, academic_level, phone, city) FROM stdin;
1	18	1	ENSCS-2026-001	Ahmed	Bensaid	2006-03-14	2CP	0661200001	Setif
2	19	1	ENSCS-2026-002	Yasmine	Kaci	2006-07-22	2CP	0661200002	Algiers
3	20	1	ENSCS-2026-003	Karim	Merabet	2005-11-05	2CP	0661200003	Constantine
4	21	1	ENSCS-2026-004	Lina	Hamdi	2006-01-19	2CP	0661200004	Oran
5	22	1	ENSCS-2026-005	Mehdi	Slimani	2006-05-30	2CP	0661200005	Bejaia
6	23	2	ENSCS-2026-006	Ines	Ziani	2006-09-12	2CP	0661200006	Algiers
7	24	2	ENSCS-2026-007	Walid	Taleb	2005-12-01	2CP	0661200007	Setif
8	25	2	ENSCS-2026-008	Sara	Chabane	2006-04-08	2CP	0661200008	Blida
9	26	3	ENSCS-2026-009	Amine	Rahmani	2006-02-25	2CP	0661200009	Annaba
10	27	3	ENSCS-2026-010	Meriem	Djebbar	2006-08-17	2CP	0661200010	Tizi Ouzou
11	28	1	ENSCS-2026-011	Youcef	Naceri	2005-06-11	1CS	0661200011	Setif
12	29	1	ENSCS-2026-012	Nadia	Larbi	2005-10-29	1CS	0661200012	Algiers
13	30	2	ENSCS-2026-013	Ramy	Guesmi	2005-03-03	1CS	0661200013	Batna
14	31	2	ENSCS-2026-014	Manel	Aissaoui	2005-07-15	1CS	0661200014	Constantine
15	32	3	ENSCS-2026-015	Bilal	Ferhat	2005-01-27	1CS	0661200015	Oran
16	33	3	ENSCS-2026-016	Chaima	Ouali	2005-09-09	1CS	0661200016	Tipaza
17	34	4	ENSCS-2026-017	Anis	Yahiaoui	2004-11-18	2CS	0661200017	Algiers
18	35	4	ENSCS-2026-018	Lydia	Bouzid	2004-04-21	2CS	0661200018	Bejaia
19	36	4	ENSCS-2026-019	Sofiane	Khellaf	2004-08-04	2CS	0661200019	Setif
20	37	5	ENSCS-2026-020	Imane	Mokrani	2007-02-10	1CP	0661200020	Blida
\.


--
-- Data for Name: teachers; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.teachers (teacher_id, user_id, department_id, first_name, last_name, rank, phone) FROM stdin;
1	3	1	Djahida	Belayadi	MCA	0550110001
2	4	1	BenAbbes	Abbas	MCA	0550110002
3	5	3	Mohamed	Lahlou	PROF	0550110003
4	6	2	Abla	Chad	MCA	0550110004
5	7	3	Karim	Mansouri	MCB	0550110005
6	8	5	Salima	Boudiaf	PROF	0550110006
7	9	2	Rachid	Khelifi	MCB	0550110007
8	10	2	Nadia	Zerrouki	MCA	0550110008
9	11	2	Yacine	Benali	MCB	0550110009
10	12	1	Farid	Haddad	PROF	0550110010
11	13	2	Hakim	Meziane	Substitute	0550110011
12	14	4	Leila	Saidi	MCA	0550110012
13	15	1	Omar	Toumi	MCB	0550110013
14	16	3	Walid	Cherif	MCB	0550110014
15	17	5	Tarek	Amrani	Substitute	0550110015
\.


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (user_id, username, email, password_hash, role, created_at) FROM stdin;
1	admin_sys	admin@enscs.edu.dz	240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9	ADMIN	2026-12-26 20:20:44.611113
2	admin_scolarite	scolarite@enscs.edu.dz	240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9	ADMIN	2026-12-26 20:20:44.611113
3	t_belayadi	d.belayadi@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
4	t_abbas	b.abbas@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
5	t_lahlou	m.lahlou@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
6	t_chad	a.chad@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
7	t_mansouri	k.mansouri@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
8	t_boudiaf	s.boudiaf@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
9	t_khelifi	r.khelifi@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
10	t_zerrouki	n.zerrouki@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
11	t_benali	y.benali@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
12	t_haddad	f.haddad@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
13	t_meziane	h.meziane@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
14	t_saidi	l.saidi@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
15	t_toumi	o.toumi@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
16	t_cherif	w.cherif@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
17	t_amrani	t.amrani@enscs.edu.dz	cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416	TEACHER	2026-12-26 20:20:44.611113
18	s_ahmed	ahmed.b@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
19	s_yasmine	yasmine.k@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
20	s_karim	karim.m@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
21	s_lina	lina.h@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
22	s_mehdi	mehdi.s@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
23	s_ines	ines.z@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
24	s_walid	walid.t@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
25	s_sara	sara.c@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
26	s_amine	amine.r@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
27	s_meriem	meriem.d@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
28	s_youcef	youcef.n@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
29	s_nadia	nadia.l@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
30	s_ramy	ramy.g@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
31	s_manel	manel.a@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
32	s_bilal	bilal.f@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
33	s_chaima	chaima.o@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
34	s_anis	anis.y@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
35	s_lydia	lydia.b@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
36	s_sofiane	sofiane.k@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
37	s_imane	imane.m@enscs.edu.dz	703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b	STUDENT	2026-12-26 20:20:44.611113
\.


--
-- Name: courses_course_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.courses_course_id_seq', 16, true);


--
-- Name: departments_department_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.departments_department_id_seq', 5, true);


--
-- Name: enrollments_enrollment_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.enrollments_enrollment_id_seq', 42, true);


--
-- Name: grades_grade_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.grades_grade_id_seq', 83, true);


--
-- Name: practical_works_pw_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.practical_works_pw_id_seq', 16, true);


--
-- Name: rooms_room_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.rooms_room_id_seq', 15, true);


--
-- Name: schedules_schedule_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.schedules_schedule_id_seq', 18, true);


--
-- Name: students_student_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.students_student_id_seq', 20, true);


--
-- Name: teachers_teacher_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.teachers_teacher_id_seq', 15, true);


--
-- Name: users_user_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_user_id_seq', 38, true);


--
-- Name: courses pk_courses; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.courses
    ADD CONSTRAINT pk_courses PRIMARY KEY (course_id);


--
-- Name: departments pk_departments; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.departments
    ADD CONSTRAINT pk_departments PRIMARY KEY (department_id);


--
-- Name: enrollments pk_enrollments; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.enrollments
    ADD CONSTRAINT pk_enrollments PRIMARY KEY (enrollment_id);


--
-- Name: grades pk_grades; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.grades
    ADD CONSTRAINT pk_grades PRIMARY KEY (grade_id);


--
-- Name: practical_works pk_practical_works; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.practical_works
    ADD CONSTRAINT pk_practical_works PRIMARY KEY (pw_id);


--
-- Name: rooms pk_rooms; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.rooms
    ADD CONSTRAINT pk_rooms PRIMARY KEY (room_id);


--
-- Name: schedules pk_schedules; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedules
    ADD CONSTRAINT pk_schedules PRIMARY KEY (schedule_id);


--
-- Name: students pk_students; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT pk_students PRIMARY KEY (student_id);


--
-- Name: teachers pk_teachers; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT pk_teachers PRIMARY KEY (teacher_id);


--
-- Name: users pk_users; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT pk_users PRIMARY KEY (user_id);


--
-- Name: courses uq_courses_code; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.courses
    ADD CONSTRAINT uq_courses_code UNIQUE (course_code);


--
-- Name: departments uq_departments_name; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.departments
    ADD CONSTRAINT uq_departments_name UNIQUE (dept_name);


--
-- Name: enrollments uq_enrollments_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.enrollments
    ADD CONSTRAINT uq_enrollments_unique UNIQUE (student_id, course_id, academic_year);


--
-- Name: rooms uq_rooms_building_no; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.rooms
    ADD CONSTRAINT uq_rooms_building_no UNIQUE (building, room_no);


--
-- Name: schedules uq_schedules_room_slot; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedules
    ADD CONSTRAINT uq_schedules_room_slot UNIQUE (room_id, day_of_week, start_time);


--
-- Name: students uq_students_reg_num; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT uq_students_reg_num UNIQUE (registration_num);


--
-- Name: students uq_students_user; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT uq_students_user UNIQUE (user_id);


--
-- Name: teachers uq_teachers_user; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT uq_teachers_user UNIQUE (user_id);


--
-- Name: users uq_users_email; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uq_users_email UNIQUE (email);


--
-- Name: users uq_users_username; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uq_users_username UNIQUE (username);


--
-- Name: idx_enrollments_course; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_enrollments_course ON public.enrollments USING btree (course_id);


--
-- Name: idx_enrollments_student; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_enrollments_student ON public.enrollments USING btree (student_id);


--
-- Name: idx_grades_enrollment; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_grades_enrollment ON public.grades USING btree (enrollment_id);


--
-- Name: idx_schedules_course; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_schedules_course ON public.schedules USING btree (course_id);


--
-- Name: courses fk_courses_department; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.courses
    ADD CONSTRAINT fk_courses_department FOREIGN KEY (department_id) REFERENCES public.departments(department_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: courses fk_courses_teacher; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.courses
    ADD CONSTRAINT fk_courses_teacher FOREIGN KEY (teacher_id) REFERENCES public.teachers(teacher_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: enrollments fk_enrollments_course; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.enrollments
    ADD CONSTRAINT fk_enrollments_course FOREIGN KEY (course_id) REFERENCES public.courses(course_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: enrollments fk_enrollments_student; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.enrollments
    ADD CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES public.students(student_id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: grades fk_grades_enrollment; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.grades
    ADD CONSTRAINT fk_grades_enrollment FOREIGN KEY (enrollment_id) REFERENCES public.enrollments(enrollment_id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: grades fk_grades_pw; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.grades
    ADD CONSTRAINT fk_grades_pw FOREIGN KEY (pw_id) REFERENCES public.practical_works(pw_id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: practical_works fk_pw_course; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.practical_works
    ADD CONSTRAINT fk_pw_course FOREIGN KEY (course_id) REFERENCES public.courses(course_id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: practical_works fk_pw_teacher; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.practical_works
    ADD CONSTRAINT fk_pw_teacher FOREIGN KEY (teacher_id) REFERENCES public.teachers(teacher_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: schedules fk_schedules_course; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedules
    ADD CONSTRAINT fk_schedules_course FOREIGN KEY (course_id) REFERENCES public.courses(course_id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: schedules fk_schedules_room; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedules
    ADD CONSTRAINT fk_schedules_room FOREIGN KEY (room_id) REFERENCES public.rooms(room_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: schedules fk_schedules_teacher; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.schedules
    ADD CONSTRAINT fk_schedules_teacher FOREIGN KEY (teacher_id) REFERENCES public.teachers(teacher_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: students fk_students_department; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT fk_students_department FOREIGN KEY (department_id) REFERENCES public.departments(department_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: students fk_students_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.students
    ADD CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: teachers fk_teachers_department; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT fk_teachers_department FOREIGN KEY (department_id) REFERENCES public.departments(department_id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: teachers fk_teachers_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.teachers
    ADD CONSTRAINT fk_teachers_user FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict QuQnybdp57hBVwnGszmgIzp7dERDR0wOoUHgHc8vDz2z91ayROHdD6GKm0aj9Nf

