package enscs;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Live JDBC test. Run on the disposable seed only. DML rolls back. */
public class Integration {
    static void expect(boolean pass) {
        if(!pass)throw new AssertionError("Unexpected database result");
    }
    public static void main(String[] args) throws Exception {
        try(SchoolDb ignored=SchoolDb.login("s_ahmed","incorrect")) {
            throw new AssertionError("Invalid login accepted");
        } catch(SQLException ex) {
            if(!ex.getSQLState().startsWith("28"))throw ex;
        }
        for(var login:List.of(new String[]{"admin_sys","admin123","ADMIN"},
                new String[]{"t_belayadi","teacher123","TEACHER"},new String[]{"s_ahmed","student123","STUDENT"})) {
            try(SchoolDb db=SchoolDb.login(login[0],login[1])) {
                expect(db.role.equals(login[2]));
                for(var page:Catalog.pages(db.role))expect(db.query(page.sql()).getRowCount()>0);
                if(!db.role.equals("ADMIN"))continue;
                expect(OverviewData.load(db).totals().equals(List.of(20,20,21,50)));
                for(var sql:Catalog.reports().values())expect(db.query(sql).getRowCount()>0);
                db.connection.setAutoCommit(false);
                try {
                    int room=create(db,Catalog.ROOMS,"T","Demo",24);
                    int course=create(db,Catalog.COURSES,"DEMO","Demo course",1,1,"S1",2,"Today's test");
                    int pw=create(db,Catalog.WORK,course,1,"Demo practical",LocalDate.of(2026,11,1),null);
                    int en=create(db,Catalog.ENROLLMENTS,1,course,"2026-2027",LocalDate.of(2026,9,1));
                    int grade=create(db,Catalog.GRADES,en,"TP",pw,18,1,LocalDate.of(2026,11,5));
                    var values=db.form(Catalog.GRADES,grade).values();values[3]=21;
                    Savepoint before=db.connection.setSavepoint();
                    try {db.save(Catalog.GRADES,grade,values);throw new AssertionError("Grade accepted");}
                    catch(SQLException ex){expect(ex.getSQLState().equals("23514"));db.connection.rollback(before);}
                    db.delete(Catalog.GRADES,grade);db.delete(Catalog.ENROLLMENTS,en);
                    db.delete(Catalog.WORK,pw);db.delete(Catalog.COURSES,course);db.delete(Catalog.ROOMS,room);
                } finally {db.connection.rollback();}
            }
        }
        System.out.println("JDBC logins, pages, reports, five CRUD cycles and grade constraint passed.");
    }
    static int create(SchoolDb db,Catalog.Entity entity,Object... row) throws Exception {
        db.save(entity,null,row);
        try(PreparedStatement st=db.connection.prepareStatement("SELECT currval(pg_get_serial_sequence(?,?))")) {
            st.setString(1,entity.table());st.setString(2,entity.key());
            try(ResultSet rs=st.executeQuery()){
                expect(rs.next());int id=rs.getInt(1);
                var original=db.form(entity,id).values();
                db.save(entity,id,original);
                expect(Arrays.equals(original,db.form(entity,id).values()));
                return id;
            }
        }
    }
}
