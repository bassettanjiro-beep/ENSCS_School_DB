package enscs;

import java.sql.*;
import java.util.*;
import javax.swing.table.DefaultTableModel;

/** One connection per signed-in person. All values travel as JDBC parameters. */
final class SchoolDb implements AutoCloseable {
    record Option(Object key,String label) {
        @Override public String toString() { return label; }
    }
    record Form(Object[] values,Map<String,List<Option>> choices) {}
    final Connection connection;
    final String username,role;
    private SchoolDb(Connection c,String username,String role) {
        this.connection=c; this.username=username; this.role=role;
    }
    static SchoolDb login(String name,String password) throws SQLException {
        if (!name.matches("[a-z][a-z0-9_]{0,49}") || password.isEmpty())
            throw new SQLException("Invalid login","28000");
        String url=System.getenv().getOrDefault("SCHOOL_DB_URL","jdbc:postgresql://127.0.0.1:5432/school_db");
        Properties p=new Properties();
        p.setProperty("user","enscs_"+name);
        p.setProperty("password",password);
        p.setProperty("connectTimeout","6");
        p.setProperty("socketTimeout","20");
        p.setProperty("prepareThreshold","1");
        Connection c=DriverManager.getConnection(url,p);
        try (PreparedStatement st=c.prepareStatement("SELECT public.school_login(?)")) {
            st.setString(1,password);
            try (ResultSet result=st.executeQuery()) {
                if (!result.next() || result.getString(1)==null) throw new SQLException("Invalid login","28000");
                return new SchoolDb(c,name,result.getString(1));
            }
        } catch(SQLException ex) { c.close(); throw ex; }
    }
    static DefaultTableModel table(String[] columns) {
        return new DefaultTableModel(columns,0) {
            @Override public boolean isCellEditable(int row,int column) {return false;}
            @Override public Class<?> getColumnClass(int column) {
                for(int i=0;i<getRowCount();i++) {
                    Object v=getValueAt(i,column);
                    if(v!=null) return v.getClass();
                }
                return String.class;
            }
        };
    }
    static String heading(String name) {
        if(name.equals("gpa"))return "GPA";
        return Character.toUpperCase(name.charAt(0))+name.substring(1).replace('_',' ');
    }
    DefaultTableModel query(String sql) throws SQLException {
        try (PreparedStatement st=connection.prepareStatement(sql);ResultSet r=st.executeQuery()) {
            ResultSetMetaData md=r.getMetaData();
            String[] headings=new String[md.getColumnCount()];
            for(int i=0;i<headings.length;i++) headings[i]=heading(md.getColumnLabel(i+1));
            var model=table(headings);
            while(r.next()) {
                Object[] row=new Object[headings.length];
                for(int i=0;i<row.length;i++) row[i]=r.getObject(i+1);
                model.addRow(row);
            }
            return model;
        }
    }
    Form form(Catalog.Entity e,Integer id) throws SQLException {
        var options=new HashMap<String,List<Option>>();
        Object[] values=new Object[e.fields().size()];
        if(id!=null) try(PreparedStatement st=connection.prepareStatement(e.read())) {
            st.setInt(1,id);
            try(ResultSet result=st.executeQuery()) {
                if(!result.next()) throw new SQLException("Record removed","02000");
                for(int i=0;i<values.length;i++) values[i]=result.getObject(i+1);
            }
        }
        for(var f:e.fields()) {
            if(!f.kind().equals("lookup")) continue;
            var items=new ArrayList<Option>();
            if(f.optional()) items.add(new Option(null,"None"));
            try(PreparedStatement st=connection.prepareStatement(f.source());ResultSet r=st.executeQuery()) {
                while(r.next()) items.add(new Option(r.getInt(1),r.getString(2)));
            }
            options.put(f.column(),items);
        }
        return new Form(values,options);
    }
    void save(Catalog.Entity e,Integer id,Object[] values) throws SQLException {
        try(PreparedStatement st=connection.prepareStatement(id==null?e.insert():e.update())) {
            for(int i=0;i<values.length;i++) st.setObject(i+1,values[i]);
            if(id!=null) st.setInt(values.length+1,id);
            if(st.executeUpdate()!=1) throw new SQLException("Record removed","02000");
        }
    }
    void delete(Catalog.Entity e,int id) throws SQLException {
        try(PreparedStatement st=connection.prepareStatement(e.delete())) {
            st.setInt(1,id);
            if(st.executeUpdate()!=1) throw new SQLException("Record removed","02000");
        }
    }
    @Override public void close() throws SQLException { connection.close(); }
}
