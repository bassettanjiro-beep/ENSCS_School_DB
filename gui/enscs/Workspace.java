package enscs;

import enscs.ui.Symbol;
import enscs.ui.TabBar;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;
import static enscs.ui.Glass.*;
import static enscs.ui.Glass.Style.*;

/** Role-specific navigation. Restricted users never construct an administrator dashboard. */
final class Workspace extends Backdrop {
    private final Map<String,Catalog.Page> pages=new LinkedHashMap<>();
    private final Map<String,List<String>> groups=new LinkedHashMap<>();
    private final Map<String,Pill> tabs=new LinkedHashMap<>();
    private final TabBar nav=new TabBar();
    final RecordsView records;
    final Overview overview;
    private final CardLayout layout=new CardLayout();
    private final JPanel body=panel(layout);
    Runnable refresh=()->{};
    private boolean home;
    Workspace(String name,String role,Map<String,String> reports,Runnable logout) {
        super(new BorderLayout(0,22));
        setBorder(new EmptyBorder(19,31,18,31));
        for(var page:Catalog.pages(role))pages.put(page.title(),page);
        boolean admin=role.equals("ADMIN");
        records=new RecordsView(admin?reports:Map.of());
        records.reload=()->refresh.run();
        overview=admin?new Overview(this::navigate,()->refresh.run()):null;
        body.add(records,"records");
        if(admin) {
            body.add(overview,"overview");
            groups.put("Overview",List.of("Overview"));
            groups.put("People",List.of("Students","Teachers"));
            groups.put("Academics",List.of("Courses","Enrollments","Practical work","Rooms"));
            groups.put("Timetable",List.of("Timetable"));
            groups.put("Results",List.of("Grades","Course results","Semester GPA"));
            groups.put("Reports",List.of("Query dashboard"));
        } else {
            for(String title:pages.keySet())groups.put(title,List.of(title));
        }
        JPanel bar=panel(new BorderLayout());
        bar.setBorder(pad(0,6));
        JLabel logo=brand();logo.setPreferredSize(new Dimension(188,54));bar.add(logo,BorderLayout.WEST);
        nav.setBorder(new EmptyBorder(6,7,10,7));
        groups.forEach((title,links)->{
            Pill tab=new Pill(title,null,CLEAR,()->navigate(links.get(0)));
            tab.setBorder(pad(12,15));nav.add(tab);tabs.put(title,tab);
        });
        JPanel center=panel(new FlowLayout(FlowLayout.CENTER,0,0));center.add(nav);bar.add(center);
        JLabel account=label(name,13,true,INK);account.setIcon(new Initials(name,36));
        account.setToolTipText(role.toLowerCase(Locale.ROOT));account.setIconTextGap(9);
        account.setPreferredSize(new Dimension(132,42));
        Pill out=iconButton(Symbol.EXIT,"Sign out",LIGHT,logout);
        JPanel right=row(6,account,out);right.setBorder(new EmptyBorder(6,0,0,0));
        bar.add(right,BorderLayout.EAST);add(bar,BorderLayout.NORTH);add(body);
    }
    void start(){navigate(groups.values().iterator().next().get(0));}
    boolean isHome(){return home;}
    void navigate(String name) {
        String group=groups.entrySet().stream().filter(e->e.getValue().contains(name))
            .map(Map.Entry::getKey).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown page"));
        nav.select(tabs.get(group));
        home=name.equals("Overview");
        layout.show(body,home?"overview":"records");
        if(home)refresh.run();
        else records.open(pages.get(name),groups.get(group),this::navigate);
    }
}
