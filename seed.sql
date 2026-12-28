-- ============================================================
-- ENSCS Database Project — Topic 2.1: School Management System
-- Seed Data (Test Accounts, 10 Tables, Realistic Grades)
-- ============================================================

-- 1. USERS (1 Admin, 5 Teachers, 10 Students)
-- Passwords: admin123 | teacher123 | student123 (SHA-256 hashed)
INSERT INTO users (username, email, password_hash, role) VALUES
    ('admin_sys',  'admin@enscs.dz',      encode(sha256('admin123'::bytea),   'hex'), 'ADMIN'),
    -- Teachers (user_id 2..6)
    ('t_belayadi', 'd.belayadi@enscs.dz', encode(sha256('teacher123'::bytea), 'hex'), 'TEACHER'),
    ('t_khelifi',  'k.khelifi@enscs.dz',  encode(sha256('teacher123'::bytea), 'hex'), 'TEACHER'),
    ('t_mansouri', 'm.mansouri@enscs.dz', encode(sha256('teacher123'::bytea), 'hex'), 'TEACHER'),
    ('t_zerrouki', 'n.zerrouki@enscs.dz', encode(sha256('teacher123'::bytea), 'hex'), 'TEACHER'),
    ('t_haddad',   'r.haddad@enscs.dz',   encode(sha256('teacher123'::bytea), 'hex'), 'TEACHER'),
    -- Students (user_id 7..16)
    ('s_ahmed',    'a.benali@enscs.dz',   encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_amira',    'a.cherif@enscs.dz',   encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_yacine',   'y.bouzid@enscs.dz',   encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_lina',     'l.meziane@enscs.dz',  encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_karim',    'k.saadi@enscs.dz',    encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_sarah',    's.toumi@enscs.dz',    encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_mehdi',    'm.rahmani@enscs.dz',  encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_ines',     'i.boudiaf@enscs.dz',  encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_walid',    'w.ferhat@enscs.dz',   encode(sha256('student123'::bytea), 'hex'), 'STUDENT'),
    ('s_nadia',    'n.kaci@enscs.dz',     encode(sha256('student123'::bytea), 'hex'), 'STUDENT');

-- 2. DEPARTMENTS (department_id 1..5)
INSERT INTO departments (dept_name) VALUES
    ('Cybersecurity & Networks'),
    ('Computer Science'),
    ('AI & Data Science'),
    ('Software Engineering'),
    ('Applied Mathematics');

-- 3. TEACHERS (teacher_id 1..5)
INSERT INTO teachers (user_id, department_id, first_name, last_name, rank, phone) VALUES
    (2, 2, 'Djahida', 'Belayadi', 'MCA',  '0550112233'),
    (3, 1, 'Khaled',  'Khelifi',  'PROF', '0551223344'),
    (4, 3, 'Meriem',  'Mansouri', 'MCB',  '0552334455'),
    (5, 4, 'Nabil',   'Zerrouki', 'MCA',  '0553445566'),
    (6, 5, 'Rachid',  'Haddad',   'PROF', '0554556677');

-- 4. STUDENTS (student_id 1..10)
INSERT INTO students (user_id, department_id, registration_num, first_name, last_name, dob, academic_level, phone, city) VALUES
    (7,  1, '2026CS001', 'Ahmed',  'Benali',  '2006-03-14', '2CP', '0661100001', 'Bejaia'),
    (8,  1, '2026CS002', 'Amira',  'Cherif',  '2006-07-22', '2CP', '0661100002', 'Algiers'),
    (9,  2, '2026CS003', 'Yacine', 'Bouzid',  '2005-11-05', '1CS', '0661100003', 'Setif'),
    (10, 2, '2026CS004', 'Lina',   'Meziane', '2006-01-19', '2CP', '0661100004', 'Tizi Ouzou'),
    (11, 3, '2026CS005', 'Karim',  'Saadi',   '2005-09-30', '1CS', '0661100005', 'Oran'),
    (12, 3, '2026CS006', 'Sarah',  'Toumi',   '2006-05-12', '2CP', '0661100006', 'Constantine'),
    (13, 4, '2026CS007', 'Mehdi',  'Rahmani', '2005-12-03', '1CS', '0661100007', 'Blida'),
    (14, 1, '2026CS008', 'Ines',   'Boudiaf', '2006-04-27', '2CP', '0661100008', 'Bejaia'),
    (15, 4, '2026CS009', 'Walid',  'Ferhat',  '2005-08-15', '1CS', '0661100009', 'Annaba'),
    (16, 5, '2026CS010', 'Nadia',  'Kaci',    '2006-02-08', '2CP', '0661100010', 'Algiers');

-- 5. ROOMS (room_id 1..6)
INSERT INTO rooms (building, room_no, capacity) VALUES
    ('A', 'AMPHI-1', 150),
    ('A', 'TD-101',   35),
    ('A', 'TD-102',   35),
    ('B', 'LAB-201',  25),
    ('B', 'LAB-202',  25),
    ('C', 'SEC-301',  30);

-- 6. COURSES (course_id 1..6)
INSERT INTO courses (department_id, teacher_id, course_code, title, description, semester, coefficient) VALUES
    (2, 1, 'DB201',  'Database Systems',       'Relational model, 3NF normalization, SQL & PostgreSQL', 'S1', 4.00),
    (1, 2, 'NET202', 'Network Security',       'Firewalls, IDS/IPS, packet analysis and TLS',           'S1', 4.00),
    (5, 5, 'CRY203', 'Applied Cryptography',   'Symmetric/asymmetric ciphers, hashing and PKI',         'S1', 3.00),
    (3, 3, 'AI301',  'Machine Learning',       'Supervised and unsupervised learning foundations',      'S1', 3.00),
    (4, 4, 'SE204',  'Software Engineering',   'UML, agile workflows, testing and architecture',        'S2', 3.00),
    (2, 1, 'OS205',  'Operating Systems',      'Processes, scheduling, memory management and Linux',    'S2', 4.00);

-- 7. PRACTICAL WORKS / TPs (pw_id 1..8)
INSERT INTO practical_works (course_id, teacher_id, title, description, due_date) VALUES
    (1, 1, 'TP1: PostgreSQL Schema & Constraints', 'Create 3NF tables with PK, FK, UNIQUE, CHECK', '2026-10-20'),
    (1, 1, 'TP2: Advanced SQL & Views',            'Joins, subqueries, EXISTS, and GPA views',     '2026-11-18'),
    (2, 2, 'TP1: Wireshark Traffic Analysis',      'Capture and inspect TCP/TLS handshakes',       '2026-10-25'),
    (2, 2, 'TP2: Firewall Rules with iptables',    'Configure stateful packet filtering rules',    '2026-11-22'),
    (3, 5, 'TP1: AES & SHA-256 Implementation',    'Encrypt files and verify message digests',     '2026-11-05'),
    (4, 3, 'TP1: Linear & Logistic Regression',    'Train baseline models with scikit-learn',      '2026-11-12'),
    (5, 4, 'TP1: UML Class & Sequence Diagrams',   'Model a school management application',        '2027-03-10'),
    (6, 1, 'TP1: Process Synchronization in C',    'Mutexes, semaphores and POSIX threads',        '2027-03-18');

-- 8. ENROLLMENTS (enrollment_id 1..24, Academic Year 2026-2027)
INSERT INTO enrollments (student_id, course_id, academic_year, enrolled_at) VALUES
    -- Student 1 (Ahmed): DB, NET, CRY
    (1, 1, '2026-2027', '2026-09-15'),
    (1, 2, '2026-2027', '2026-09-15'),
    (1, 3, '2026-2027', '2026-09-15'),
    -- Student 2 (Amira): DB, NET, CRY
    (2, 1, '2026-2027', '2026-09-15'),
    (2, 2, '2026-2027', '2026-09-15'),
    (2, 3, '2026-2027', '2026-09-15'),
    -- Student 3 (Yacine): DB, AI, SE
    (3, 1, '2026-2027', '2026-09-16'),
    (3, 4, '2026-2027', '2026-09-16'),
    (3, 5, '2026-2027', '2026-09-16'),
    -- Student 4 (Lina): DB, NET, AI
    (4, 1, '2026-2027', '2026-09-16'),
    (4, 2, '2026-2027', '2026-09-16'),
    (4, 4, '2026-2027', '2026-09-16'),
    -- Student 5 (Karim): DB, AI, CRY
    (5, 1, '2026-2027', '2026-09-17'),
    (5, 4, '2026-2027', '2026-09-17'),
    (5, 3, '2026-2027', '2026-09-17'),
    -- Student 6 (Sarah): DB, AI
    (6, 1, '2026-2027', '2026-09-17'),
    (6, 4, '2026-2027', '2026-09-17'),
    -- Student 7 (Mehdi): DB, SE, OS
    (7, 1, '2026-2027', '2026-09-18'),
    (7, 5, '2026-2027', '2026-09-18'),
    (7, 6, '2026-2027', '2026-09-18'),
    -- Student 8 (Ines): NET, CRY
    (8, 2, '2026-2027', '2026-09-18'),
    (8, 3, '2026-2027', '2026-09-18'),
    -- Student 9 (Walid): DB, NET
    (9, 1, '2026-2027', '2026-09-19'),
    -- Student 10 (Nadia): DB, CRY
    (10, 3, '2026-2027', '2026-09-19');

-- 9. GRADES (TP weight 0.40 + EXAM weight 0.60, all within 0..20)
INSERT INTO grades (enrollment_id, pw_id, assessment_type, grade, weight, graded_at) VALUES
    -- Ahmed (enrollments 1, 2, 3)
    (1, 1,    'TP',   17.50, 0.40, '2026-10-28'),
    (1, NULL, 'EXAM', 16.00, 0.60, '2026-12-20'),
    (2, 3,    'TP',   15.00, 0.40, '2026-11-02'),
    (2, NULL, 'EXAM', 14.50, 0.60, '2026-12-21'),
    (3, 5,    'TP',   18.00, 0.40, '2026-11-10'),
    (3, NULL, 'EXAM', 16.50, 0.60, '2026-12-22'),
    -- Amira (enrollments 4, 5, 6)
    (4, 1,    'TP',   18.50, 0.40, '2026-10-28'),
    (4, NULL, 'EXAM', 17.50, 0.60, '2026-12-20'),
    (5, 3,    'TP',   16.00, 0.40, '2026-11-02'),
    (5, NULL, 'EXAM', 17.00, 0.60, '2026-12-21'),
    (6, 5,    'TP',   15.50, 0.40, '2026-11-10'),
    (6, NULL, 'EXAM', 16.00, 0.60, '2026-12-22'),
    -- Yacine (enrollments 7, 8, 9)
    (7, 2,    'TP',   13.00, 0.40, '2026-11-25'),
    (7, NULL, 'EXAM', 12.50, 0.60, '2026-12-20'),
    (8, 6,    'TP',   14.50, 0.40, '2026-11-20'),
    (8, NULL, 'EXAM', 13.50, 0.60, '2026-12-23'),
    (9, 7,    'TP',   15.00, 0.40, '2027-03-15'),
    -- Lina (enrollments 10, 11, 12)
    (10, 1,    'TP',   16.00, 0.40, '2026-10-28'),
    (10, NULL, 'EXAM', 15.50, 0.60, '2026-12-20'),
    (11, 4,    'TP',   14.00, 0.40, '2026-11-28'),
    (11, NULL, 'EXAM', 13.00, 0.60, '2026-12-21'),
    (12, 6,    'TP',   17.00, 0.40, '2026-11-20'),
    (12, NULL, 'EXAM', 16.50, 0.60, '2026-12-23'),
    -- Karim (enrollments 13, 14, 15)
    (13, 2,    'TP',   11.00, 0.40, '2026-11-25'),
    (13, NULL, 'EXAM',  9.50, 0.60, '2026-12-20'),
    (14, 6,    'TP',   12.00, 0.40, '2026-11-20'),
    (14, NULL, 'EXAM', 11.50, 0.60, '2026-12-23'),
    (15, 5,    'TP',   10.50, 0.40, '2026-11-10'),
    (15, NULL, 'EXAM',  8.50, 0.60, '2026-12-22'),
    -- Sarah (enrollments 16, 17)
    (16, 1,    'TP',   15.50, 0.40, '2026-10-28'),
    (16, NULL, 'EXAM', 14.00, 0.60, '2026-12-20'),
    (17, 6,    'TP',   16.50, 0.40, '2026-11-20'),
    (17, NULL, 'EXAM', 15.00, 0.60, '2026-12-23'),
    -- Mehdi (enrollments 18, 19, 20)
    (18, 2,    'TP',   14.00, 0.40, '2026-11-25'),
    (18, NULL, 'EXAM', 13.00, 0.60, '2026-12-20'),
    (19, 7,    'TP',   16.00, 0.40, '2027-03-15'),
    (20, 8,    'TP',   15.00, 0.40, '2027-03-22'),
    -- Ines (enrollments 21, 22)
    (21, 4,    'TP',   17.00, 0.40, '2026-11-28'),
    (21, NULL, 'EXAM', 18.00, 0.60, '2026-12-21'),
    (22, 5,    'TP',   16.50, 0.40, '2026-11-10'),
    (22, NULL, 'EXAM', 17.50, 0.60, '2026-12-22'),
    -- Walid (enrollment 23) & Nadia (enrollment 24)
    (23, 1,    'TP',   12.50, 0.40, '2026-10-28'),
    (23, NULL, 'EXAM', 11.00, 0.60, '2026-12-20'),
    (24, 5,    'TP',   19.00, 0.40, '2026-11-10'),
    (24, NULL, 'EXAM', 18.50, 0.60, '2026-12-22');

-- 10. SCHEDULES (10 weekly timetable slots)
INSERT INTO schedules (course_id, teacher_id, room_id, day_of_week, start_time, end_time, session_type) VALUES
    (1, 1, 1, 'Sunday',    '08:30', '10:00', 'LECTURE'),
    (1, 1, 4, 'Sunday',    '10:15', '11:45', 'TP'),
    (2, 2, 1, 'Monday',    '08:30', '10:00', 'LECTURE'),
    (2, 2, 6, 'Monday',    '13:00', '14:30', 'TP'),
    (3, 5, 2, 'Tuesday',   '08:30', '10:00', 'LECTURE'),
    (3, 5, 3, 'Tuesday',   '10:15', '11:45', 'TD'),
    (4, 3, 1, 'Wednesday', '09:00', '10:30', 'LECTURE'),
    (4, 3, 5, 'Wednesday', '13:30', '15:00', 'TP'),
    (5, 4, 2, 'Thursday',  '08:30', '10:00', 'LECTURE'),
    (6, 1, 4, 'Thursday',  '10:15', '11:45', 'TP');
    
