package enscs;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

// Only identifiers declared in this catalogue may appear in generated SQL.
final class Catalog {
    record Field(String column, String label, String kind, String source, boolean optional) {}
    record Entity(String table, String key, List<Field> fields) {
        String columns() {
            return fields.stream().map(Field::column).collect(Collectors.joining(","));
        }
        String read() { return "SELECT "+columns()+" FROM "+table+" WHERE "+key+"=?"; }
        String insert() {
            return "INSERT INTO "+table+" ("+columns()+") VALUES ("+
                String.join(",",Collections.nCopies(fields.size(),"?"))+")";
        }
        String update() {
            return "UPDATE "+table+" SET "+columns().replace(",", "=?,")+"=? WHERE "+key+"=?";
        }
        String delete() { return "DELETE FROM "+table+" WHERE "+key+"=?"; }
    }
    record Page(String title, String description, String sql, Entity editor) {}
    private static Field field(String key,String label,String kind) {
        return new Field(key,label,kind,"",false);
    }
    private static Field choice(String key,String label,String values) {
        return new Field(key,label,"choice",values,false);
    }
    private static Field lookup(String key,String label,String query) {
        return new Field(key,label,"lookup",query,false);
    }
    static final Field COURSE=lookup("course_id","Course",
        "SELECT course_id,course_code||'   '||title FROM courses ORDER BY course_code");
    static final Field TEACHER=lookup("teacher_id","Teacher",
        "SELECT teacher_id,first_name||' '||last_name FROM teachers ORDER BY last_name");
    static final Field DESCRIPTION=new Field("description","Description","text","",true);
    static final Entity COURSES=new Entity("courses","course_id",List.of(
        field("course_code","Course code","text"),field("title","Title","text"),
        lookup("department_id","Department","SELECT department_id,dept_name FROM departments ORDER BY dept_name"),
        TEACHER,choice("semester","Semester","S1,S2"),field("coefficient","Coefficient","decimal"),DESCRIPTION));
    static final Entity ROOMS=new Entity("rooms","room_id",List.of(
        field("building","Building","text"),field("room_no","Room","text"),field("capacity","Seats","integer")));
    static final Entity WORK=new Entity("practical_works","pw_id",List.of(
        COURSE,TEACHER,field("title","Title","text"),field("due_date","Due date","date"),DESCRIPTION));
    static final Entity ENROLLMENTS=new Entity("enrollments","enrollment_id",List.of(
        lookup("student_id","Student","SELECT student_id,registration_num||'   '||first_name||' '||last_name FROM students ORDER BY registration_num"),
        COURSE,field("academic_year","Year (2026-2027)","text"),field("enrolled_at","Enrolled on","date")));
    static final Entity GRADES=new Entity("grades","grade_id",List.of(
        lookup("enrollment_id","Enrollment","""
            SELECT enrollment_id,course_code||'   '||first_name||' '||last_name||'   '||academic_year
            FROM enrollments JOIN students USING(student_id) JOIN courses USING(course_id)
            ORDER BY academic_year DESC,course_code,last_name"""),
        choice("assessment_type","Assessment","EXAM,TD,MIDTERM,QUIZ,TP"),
        new Field("pw_id","Practical (TP only)","lookup","""
            SELECT pw_id,course_code||'   '||p.title FROM practical_works p
            JOIN courses USING(course_id) ORDER BY course_code,p.title""",true),
        field("grade","Grade (0–20)","decimal"),field("weight","Weight (0–1)","decimal"),
        field("graded_at","Graded on","date")));

    static List<Page> pages(String role) {
        var list=new ArrayList<Page>();
        boolean admin=role.equals("ADMIN"), student=role.equals("STUDENT");
        if (!admin && !student && !role.equals("TEACHER")) throw new IllegalArgumentException("Unknown role");
        if (admin) {
            list.add(new Page("Students","Find a student by registration number, name, level or department.","""
                SELECT registration_num AS registration,first_name||' '||last_name AS student,
                       academic_level AS level,dept_name AS department,city,phone
                FROM students JOIN departments USING(department_id) ORDER BY registration_num""",null));
            list.add(new Page("Teachers","Academic staff and department assignments.","""
                SELECT first_name||' '||last_name AS teacher,rank,dept_name AS department,phone
                FROM teachers JOIN departments USING(department_id) ORDER BY last_name""",null));
            list.add(new Page("Courses","Module catalogue, instructors and coefficients.","""
                SELECT course_id,course_code AS code,title,first_name||' '||last_name AS teacher,semester,coefficient
                FROM courses JOIN teachers USING(teacher_id) ORDER BY course_code""",COURSES));
            list.add(new Page("Enrollments","One record per student, course and academic year.","""
                SELECT enrollment_id,registration_num AS registration,first_name||' '||last_name AS student,
                       course_code AS course,academic_year,enrolled_at
                FROM enrollments JOIN students USING(student_id) JOIN courses USING(course_id)
                ORDER BY academic_year DESC,registration_num,course_code""",ENROLLMENTS));
            list.add(new Page("Practical work","Assignments, supervising teachers and deadlines.","""
                SELECT pw_id,course_code AS course,p.title,first_name||' '||last_name AS supervisor,due_date
                FROM practical_works p JOIN courses c USING(course_id) JOIN teachers t ON p.teacher_id=t.teacher_id
                ORDER BY due_date,pw_id""",WORK));
            list.add(new Page("Rooms","Teaching spaces and seating capacity.",
                "SELECT room_id,building,room_no AS room,capacity FROM rooms ORDER BY building,room_no",ROOMS));
            list.add(new Page("Timetable","Weekly sessions by room and instructor.","""
                SELECT day_of_week AS day,start_time AS starts,end_time AS ends,course_code AS course,
                       session_type AS session,building||' / '||room_no AS room,last_name AS teacher
                FROM schedules s JOIN rooms USING(room_id) JOIN courses USING(course_id)
                JOIN teachers t ON s.teacher_id=t.teacher_id
                ORDER BY array_position(ARRAY['Sunday','Monday','Tuesday','Wednesday','Thursday','Saturday'],
                                         day_of_week::text),start_time""",null));
            list.add(new Page("Grades","Assessment marks out of 20. Use a decimal weight such as 0.40.","""
                SELECT grade_id,first_name||' '||last_name AS student,course_code AS course,academic_year,
                       assessment_type AS assessment,grade,weight,graded_at
                FROM grades JOIN enrollments USING(enrollment_id) JOIN students USING(student_id)
                JOIN courses USING(course_id) ORDER BY academic_year DESC,registration_num,course_code,grade_id""",GRADES));
        }
        String results=admin?"v_student_course_averages":student?"my_results":"teaching_results";
        list.add(new Page("Course results","Weighted marks out of 20 for courses with recorded assessments.",
            "SELECT student_name AS student,course_code AS code,course_title AS course,academic_year,semester,course_average AS average FROM "+
            results+" ORDER BY academic_year DESC,registration_num,semester,course_code",null));
        if (admin || student) list.add(new Page("Semester GPA","Course averages weighted by coefficient, grouped by year and semester.",
            "SELECT registration_num AS registration,student_name AS student,academic_year,semester,courses_graded,semester_gpa AS gpa FROM "+
            (admin?"v_student_semester_gpa":"my_gpa")+" ORDER BY academic_year DESC,semester,semester_gpa DESC,registration_num",null));
        return List.copyOf(list);
    }

    // The packaged queries.sql is the single source of dashboard statements.
    static Map<String,String> reports() throws IOException {
        return reports(Path.of("queries.sql"));
    }
    static Map<String,String> reports(Path file) throws IOException {
        Map<String,String> queries=new LinkedHashMap<>();
        for (String block:Files.readString(file).split("(?m)^-- report: ")) {
            if (block.isBlank()) continue;
            String[] pair=block.strip().split("\\R",2);
            queries.put(pair[0],pair[1].strip());
        }
        if (queries.size()!=8) throw new IOException("Expected eight reports in queries.sql");
        return queries;
    }
}
