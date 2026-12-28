package enscs;

import enscs.ui.Login;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.io.IOException;
import java.nio.file.Path;

public final class SchoolApp {
    final JFrame window=new JFrame("ENSCS   /   School records");
    final Map<String,String> reports;
    SchoolDb db;
    Workspace workspace;
    RecordsView desk;

    SchoolApp(Map<String,String> reports) {
        this.reports=reports;
        Rectangle bounds=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        window.setMinimumSize(new Dimension(1080,650));
        window.setSize(Math.min(1250,bounds.width),Math.min(810,bounds.height));
        window.setLocationRelativeTo(null);window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.addWindowListener(new WindowAdapter(){
            @Override public void windowClosed(WindowEvent e){disconnect(db);}
        });
        JComponent glass=(JComponent)window.getGlassPane();
        glass.addMouseListener(new MouseAdapter(){});glass.setFocusTraversalKeysEnabled(false);
        glass.setFocusCycleRoot(true);glass.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        login();window.setVisible(true);
    }
    private static void disconnect(SchoolDb connection) {
        if(connection==null)return;
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws SQLException {
                connection.close();
                return null;
            }
        }.execute();
    }

    // Database IO runs away from Swing's event dispatch thread.
    boolean busy;
    <T> void run(Callable<T> job,Consumer<T> ok,Consumer<String> fail) {
        if(busy)return;
        busy=true;window.getGlassPane().setVisible(true);window.getGlassPane().requestFocusInWindow();
        new SwingWorker<T,Void>() {
            protected T doInBackground() throws Exception {return job.call();}
            protected void done(){
                busy=false;window.getGlassPane().setVisible(false);
                try {
                    T result=get();
                    if(window.isDisplayable())ok.accept(result);
                    else if(result instanceof SchoolDb connection)disconnect(connection);
                } catch(java.util.concurrent.ExecutionException ex){
                    if(window.isDisplayable())fail.accept(message(ex.getCause()));
                } catch(InterruptedException ex){
                    Thread.currentThread().interrupt();
                    if(window.isDisplayable())fail.accept("Operation interrupted.");
                }
            }
        }.execute();
    }
    static String message(Throwable error) {
        if(error instanceof SQLException ex) return switch(Objects.toString(ex.getSQLState(),"")) {
            case "28P01","28000"->"Check your username and password.";
            case "23505"->"That record already exists. Check its unique fields.";
            case "23503"->"This record is linked to other records. Check the references before changing it.";
            case "23514"->"Check the allowed values and ensure the practical belongs to the enrolled course.";
            case "22001","22003"->"A field is too long or outside its allowed range.";
            case "02000"->"The record no longer exists. Refresh the table.";
            case "42501"->"Your account does not have permission for this action.";
            case "08001","08006","08003"->"Cannot reach PostgreSQL. Check the connection.";
            default->"Database error ("+ex.getSQLState()+"). Check the installation and retry.";
        };
        return "Operation failed. Check the selected values and try again.";
    }
    void alert(String text) {Dialogs.show(window,"School records",Dialogs.message(text),"Close",false);}
    Login form;
    void login() {
        workspace=null;desk=null;db=null;
        form=new Login(()->{
            String name=form.user.getText().strip();char[] password=form.pass.getPassword();
            form.pass.setText("");form.error.setText("Signing in…");
            run(()->{
                try {return SchoolDb.login(name,new String(password));}
                finally {Arrays.fill(password,'\0');}
            },connected->{
                db=connected;workspace=new Workspace(db.username,db.role,reports,this::logout);
                desk=workspace.records;workspace.refresh=this::load;
                desk.modify=this::editor;desk.remove=this::delete;
                window.setContentPane(workspace);window.revalidate();workspace.start();
            },err->{form.error.setText(err);form.pass.requestFocusInWindow();});
        });
        window.setContentPane(form);window.revalidate();window.repaint();form.user.requestFocusInWindow();
    }
    void logout(){run(()->{db.close();return true;},x->login(),err->login());}
    void load() {
        if(workspace.isHome()) {
            run(()->OverviewData.load(db),workspace.overview::update,err->{
                workspace.overview.failed();alert(err);
            });
            return;
        }
        String sql=desk.sql();desk.status.setText("Loading…");
        run(()->db.query(sql),model->{
            desk.showRows(model);desk.status.setText("Updated just now");
        },err->{desk.status.setText("Could not load records");alert(err);});
    }
    void delete(Integer id) {
        if(id==null)return;
        Catalog.Entity e=desk.current.editor();
        String row=desk.table.getValueAt(desk.table.getSelectedRow(),0).toString();
        if(Dialogs.show(window,"Delete from "+desk.current.title()+"?",
            Dialogs.message(row+"   •   ID "+id+"\nThis action cannot be undone."),"Delete",true))
            run(()->{db.delete(e,id);return true;},x->load(),this::alert);
    }
    void editor(Integer id) {
        Catalog.Entity e=desk.current.editor();
        run(()->db.form(e,id),data->{
            Editor editor=new Editor(e,data);
            saveDialog(e,id,editor);
        },this::alert);
    }
    void saveDialog(Catalog.Entity e,Integer id,Editor editor) {
        String title=(id==null?"Add record":"Edit record")+"   /   "+desk.current.title();
        while(Dialogs.show(window,title,editor,"Save record",true)) {
            try {
                Object[] values=editor.values();
                run(()->{db.save(e,id,values);return true;},x->load(),err->{
                    alert(err);saveDialog(e,id,editor);
                });
                return;
            } catch(IllegalArgumentException ex){alert(ex.getMessage());}
        }
    }
    /** Start an independent school window without taking ownership of the host JVM. */
    public static void launch(Path reportFile) throws IOException {
        Map<String,String> reports=Catalog.reports(reportFile);
        SwingUtilities.invokeLater(()->new SchoolApp(reports));
    }
    public static void main(String[] args) throws IOException {
        launch(Path.of(args.length==0?"queries.sql":args[0]));
    }
}
