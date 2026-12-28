package enscs;

import javax.swing.table.TableModel;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/** Typed view model for an administrator's overview. No Swing callbacks or connection state. */
record OverviewData(List<Integer> totals,int graded,int passed,List<Course> courses,
                    List<Mark> recent,List<Session> schedule) {
    record Course(String code,double mean) {}
    record Mark(String student,String code,String assessment,String grade,LocalDate date) {}
    record Session(String day,LocalTime start,LocalTime end,String title,String room,String type) {}

    static final List<String> QUERIES=List.of(
        """
        SELECT (SELECT count(*) FROM students) AS students,
               (SELECT count(*) FROM teachers) AS teachers,
               (SELECT count(*) FROM courses) AS courses,
               (SELECT count(*) FROM enrollments) AS enrollments,
               count(*) AS graded, count(*) FILTER (WHERE course_average >= 10) AS passed
        FROM v_student_course_averages""",
        """
        SELECT course_code, round(avg(course_average),2) AS mean
        FROM v_student_course_averages GROUP BY course_code
        ORDER BY count(*) DESC, course_code LIMIT 6""",
        """
        SELECT first_name||' '||last_name AS student, course_code, assessment_type, grade, graded_at
        FROM grades JOIN enrollments USING(enrollment_id)
        JOIN students USING(student_id) JOIN courses USING(course_id)
        ORDER BY graded_at DESC,grade_id DESC LIMIT 4""",
        """
        SELECT day_of_week, start_time, end_time, title, building||' / '||room_no AS room, session_type
        FROM schedules JOIN courses USING(course_id) JOIN rooms USING(room_id)
        ORDER BY start_time,course_code"""
    );
    static OverviewData load(SchoolDb db) throws SQLException {
        if(!db.role.equals("ADMIN"))throw new SQLException("Admin only","42501");
        List<TableModel> rows=new ArrayList<>();
        for(String sql:QUERIES) rows.add(db.query(sql));
        return read(rows);
    }
    private static String text(TableModel m,int row,int col){return m.getValueAt(row,col).toString();}
    static OverviewData read(List<TableModel> rows) {
        TableModel stats=rows.get(0),bars=rows.get(1),marks=rows.get(2),week=rows.get(3);
        List<Integer> counts=new ArrayList<>();
        for(int i=0;i<6;i++)counts.add(Integer.valueOf(text(stats,0,i)));
        List<Course> courses=new ArrayList<>();
        for(int i=0;i<bars.getRowCount();i++)
            courses.add(new Course(text(bars,i,0),Double.parseDouble(text(bars,i,1))));
        List<Mark> recent=new ArrayList<>();
        for(int i=0;i<marks.getRowCount();i++)
            recent.add(new Mark(text(marks,i,0),text(marks,i,1),text(marks,i,2),text(marks,i,3),
                LocalDate.parse(text(marks,i,4))));
        List<Session> schedule=new ArrayList<>();
        for(int i=0;i<week.getRowCount();i++)
            schedule.add(new Session(text(week,i,0),LocalTime.parse(text(week,i,1)),LocalTime.parse(text(week,i,2)),
                text(week,i,3),text(week,i,4),text(week,i,5)));
        return new OverviewData(List.copyOf(counts.subList(0,4)),counts.get(4),counts.get(5),
            List.copyOf(courses),List.copyOf(recent),List.copyOf(schedule));
    }
}
