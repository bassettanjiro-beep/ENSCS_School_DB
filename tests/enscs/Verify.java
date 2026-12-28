package enscs;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.*;

/** Headless rendering uses rows exported by PostgreSQL, never a second data model. */
public final class Verify {
    static void require(boolean ok,String reason) {
        if(!ok) throw new AssertionError(reason);
    }
    static AbstractButton button(Container root,String name) {
        for(Component child:root.getComponents()) {
            if(child instanceof AbstractButton b &&
               (name.equals(b.getText()) || name.equals(b.getAccessibleContext().getAccessibleName())))return b;
            if(child instanceof Container group) {
                var match=button(group,name);
                if(match!=null)return match;
            }
        }
        return null;
    }
    static void click(Container root,String name) {
        var b=button(root,name);
        require(b!=null && b.isEnabled(),"enabled button "+name);
        b.doClick(0);
    }
    static void layout(Container c) {
        c.doLayout();
        for(Component child:c.getComponents()) if(child instanceof Container sub)layout(sub);
    }
    static void capture(JPanel screen,String name) throws Exception {
        capture(screen,name,1250,800);
    }
    static void capture(JPanel screen,String name,int w,int h) throws Exception {
        screen.setSize(w,h);
        for(int i=0;i<4;i++) layout(screen);
        BufferedImage image=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        screen.printAll(g);g.dispose();
        ImageIO.write(image,"png",new File("docs/"+name+".png"));
    }
    static List<Catalog.Page> pages() throws Exception {
        var all=new ArrayList<Catalog.Page>();
        for(String role:List.of("ADMIN","TEACHER","STUDENT")) all.addAll(Catalog.pages(role));
        Catalog.reports().forEach((label,sql)->all.add(new Catalog.Page(label,"",sql,null)));
        for(String sql:OverviewData.QUERIES)all.add(new Catalog.Page("Overview","",sql,null));
        return all;
    }
    // Emit SELECT and DML preparation checks. Run as the installer on the seed DB.
    static void emit(Path dir) throws Exception {
        int seq=0;
        for(var p:pages()) {
            String path=dir.resolve("page"+seq+".tsv").toAbsolutePath().toString().replace("'","''");
            System.out.println("COPY ("+p.sql().replace(";","")+") TO '"+path+"' WITH (FORMAT csv, HEADER, DELIMITER E'\\t');\n");
            seq++;
            var e=p.editor();if(e==null) continue;
            for(var f:e.fields()) if(f.kind().equals("lookup"))System.out.println("PREPARE q"+seq+"_"+f.column()+" AS "+f.source()+";\n");
            int j=0;
            for(String sql:List.of(e.read(),e.insert(),e.update(),e.delete())) {
                int arg=0;while(sql.contains("?"))sql=sql.replaceFirst("[?]",java.util.regex.Matcher.quoteReplacement("$"+(++arg)));
                System.out.println("PREPARE q"+seq+"_"+(++j)+" AS "+sql+";\n");
            }
        }
    }
    static DefaultTableModel model(Path dir,int i) throws Exception {
        var lines=Files.readAllLines(dir.resolve("page"+i+".tsv"));
        String[] cols=lines.get(0).split("\t");
        for(int k=0;k<cols.length;k++)cols[k]=SchoolDb.heading(cols[k]);
        var m=SchoolDb.table(cols);
        for(String row:lines.subList(1,lines.size())) {
            Object[] values=Arrays.copyOf(row.split("\t",-1),cols.length,Object[].class);
            for(int k=0;k<values.length;k++) {
                if(cols[k].endsWith(" id")) values[k]=Integer.valueOf(values[k].toString());
                if(Set.of("Grade","GPA","Average","Mean").contains(cols[k]) && !values[k].toString().isBlank())
                    values[k]=new java.math.BigDecimal(values[k].toString());
            }
            m.addRow(values);
        }
        return m;
    }
    static void check(Path dir) throws Exception {
        for(String state:List.of("23503","23001"))
            require(SchoolApp.message(new SQLException("Blocked deletion",state)).contains("linked to other records"),
                "linked record message for SQLSTATE "+state);
        var workspace=new Workspace("admin_sys","ADMIN",Catalog.reports(),()->{});
        var desk=workspace.records;
        workspace.start();
        require(workspace.isHome(),"administrator overview");
        var login=new enscs.ui.Login(()->{});
        capture(login,"login");
        click(login,"Show password");
        require(!login.pass.echoCharIsSet(),"password visible");
        click(login,"Hide password");
        require(login.pass.echoCharIsSet(),"password hidden");
        click(workspace,"People");
        require(desk.current.title().equals("Students"),"people navigation");
        click(workspace,"Teachers");
        require(desk.current.title().equals("Teachers"),"staff navigation");
        int i=0;
        for(var page:Catalog.pages("ADMIN")) {
            workspace.navigate(page.title());desk.showRows(RecordData.prepare(model(dir,i++),page.editor()!=null));
            require(desk.table.getRowCount()>0,page.title());
            if(page.title().equals("Students")) {
                capture(workspace,"students");desk.search.setText("ahmed");
                require(desk.table.getRowCount()==1,"student name search");
                desk.search.setText("");desk.filter.setSelectedItem("2CP");
                require(desk.table.getRowCount()==16,"level filter");
                desk.search.setText("AHMED");
                require(desk.table.getRowCount()==1,"case insensitive indexed search with filter");
                desk.filter.setSelectedItem("1CS");
                require(desk.table.getRowCount()==0,"filter and search both apply");
                desk.search.setText("");desk.filter.setSelectedIndex(0);
                require(desk.table.getRowCount()==20,"clear both controls");
            }
            if(page.editor()!=null) {
                if(page.title().equals("Grades"))capture(workspace,"grades");
                desk.table.getRowSorter().toggleSortOrder(1);
                desk.table.setRowSelectionInterval(0,0);
                require(desk.selectedId()>0 && desk.edit.isEnabled(),"selected key");
                desk.loading();
                require(!desk.edit.isEnabled() && !desk.add.isEnabled(),"no edits while refreshing");
                desk.failed();
                require(desk.edit.isEnabled() && desk.add.isEnabled(),"edit state restored");
            }
            if(page.title().equals("Semester GPA")) capture(workspace,"results");
        }
        i+=Catalog.pages("TEACHER").size()+Catalog.pages("STUDENT").size();
        workspace.navigate("Query dashboard");
        for(int r=0;r<desk.reports.size();r++) {
            desk.reportList.setSelectedIndex(r);desk.showRows(RecordData.prepare(model(dir,i++),false));
            require(desk.table.getRowCount()>0,"empty report "+r);
            if(r==0)capture(workspace,"dashboard");
        }
        var rows=new ArrayList<TableModel>();
        for(String sql:OverviewData.QUERIES)rows.add(model(dir,i++));
        var data=OverviewData.read(rows);
        require(data.totals().equals(List.of(20,20,21,50)),"overview counts");
        require(data.courses().size()==6 && data.recent().size()==4 && data.schedule().size()==25,"dashboard data");
        workspace.navigate("Overview");
        workspace.overview.update(data);
        require(data.graded()==35 && data.passed()==30,"dashboard course pass rate");
        click(workspace,"Next day");
        click(workspace,"Previous day");
        capture(workspace,"overview");
        click(workspace,"Open Grades");
        require(desk.current.editor()==Catalog.GRADES,"grade shortcut");
        click(workspace,"Overview");
        click(workspace,"Open Timetable");
        require(desk.current.title().equals("Timetable"),"timetable shortcut");
        workspace.navigate("Overview");
        workspace.overview.update(new OverviewData(List.of(0,0,0,0),0,0,List.of(),List.of(),List.of()));
        capture(workspace,"../build/empty-overview",1064,610);
        var room=new Editor(Catalog.ROOMS,new SchoolDb.Form(new Object[]{"Z","TD-1",32},Map.of()));
        require(room.values()[2].equals(32),"capacity parsing");
        for(String role:List.of("STUDENT","TEACHER")){
            var limited=new Workspace("test",role,Catalog.reports(),()->{});
            limited.start();
            require(limited.overview==null && !limited.isHome() && limited.records.reports.isEmpty(),"role "+role);
            require(limited.records.sql().contains(role.equals("STUDENT")?"my_results":"teaching_results"),"scope");
            try {limited.navigate("Overview");throw new AssertionError("admin access");}
            catch(IllegalArgumentException expected){}
        }
        require(Catalog.pages("STUDENT").size()==2 && Catalog.pages("TEACHER").size()==1,"restricted navigation");
        System.out.println("All catalogue statements, table views, filters, row keys and report screens checked.");
    }
    public static void main(String[] args) throws Exception {
        Path dir=Path.of(args[1]);
        if(args[0].equals("export"))emit(dir);
        else SwingUtilities.invokeAndWait(()->{try {check(dir);} catch(Exception ex){throw new RuntimeException(ex);}});
    }
}
