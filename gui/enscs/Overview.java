package enscs;

import enscs.ui.Symbol;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.*;
import java.time.format.*;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import static enscs.ui.Glass.*;
import static enscs.ui.Glass.Style.*;

/** Administrator home. Links hand navigation back to the workspace. */
final class Overview extends JPanel {
    private final Consumer<String> open;
    private final String[] sections={"Students","Teachers","Courses","Enrollments"};
    private final Pill[] counts=new Pill[sections.length];
    private final BarChart chart=new BarChart();
    private final Rate ring=new Rate();
    private final JPanel recent=panel(new GridLayout(0,1));
    private final JPanel sessions=panel(new GridLayout(0,1,0,4));
    private final JLabel dayLabel=label("",14,true,WHITE);
    private final JScrollPane agenda=new JScrollPane(sessions);
    private final JLabel detail=label("Loading…",12,false,SUB);
    private static final List<String> DAYS=List.of("Sunday","Monday","Tuesday","Wednesday","Thursday","Saturday");
    private int day=Math.max(0,DAYS.indexOf(LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL,Locale.ENGLISH)));
    private List<OverviewData.Session> week=List.of();

    Overview(Consumer<String> open,Runnable refresh) {
        super(new BorderLayout(0,12));setOpaque(false);this.open=open;
        JPanel intro=panel(new BorderLayout(0,14));intro.setBorder(new EmptyBorder(0,6,3,6));
        JPanel heading=panel(new BorderLayout());
        heading.add(label("Welcome back, Admin",36,true,INK));
        JLabel date=label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",Locale.ENGLISH)),14,true,INK);
        date.setIcon(Symbol.CALENDAR);date.setIconTextGap(9);
        heading.add(row(14,date,iconButton(Symbol.REFRESH,"Refresh overview",LIGHT,refresh)),BorderLayout.EAST);
        intro.add(heading,BorderLayout.NORTH);
        JPanel stats=panel(new GridLayout(1,4,18,0));
        Symbol[] icons={Symbol.CAP,Symbol.PEOPLE,Symbol.BOOK,Symbol.FILE};
        for(int i=0;i<sections.length;i++){
            String title=sections[i];
            Pill metric=new Pill(title,icons[i],CLEAR,()->open.accept(title));
            metric.setFont(font(15,true));metric.setBorder(pad(8,2));
            counts[i]=new Pill("–",null,i==0?DARK:i==1?YELLOW:LIGHT,()->open.accept(title));
            counts[i].setPreferredSize(new Dimension(64,30));counts[i].setFont(font(15,true));
            counts[i].getAccessibleContext().setAccessibleName("Open "+title);
            stats.add(row(7,metric,counts[i]));
        }
        intro.add(stats,BorderLayout.WEST);intro.add(detail,BorderLayout.EAST);
        add(intro,BorderLayout.NORTH);

        JPanel grid=panel(new GridBagLayout());
        Card averages=widget("Course averages","Course results",false);
        averages.add(chart);
        Card rate=widget("Pass rate","Course results",false);
        rate.add(ring);
        Card marks=widget("Recent grades","Grades",false);
        marks.add(recent);
        Card schedule=widget("Weekly schedule","Timetable",true);
        JPanel planner=panel(new BorderLayout(0,12));
        JPanel controls=panel(new BorderLayout());
        controls.add(iconButton(Symbol.LEFT,"Previous day",GHOST,()->changeDay(-1)),BorderLayout.WEST);
        controls.add(iconButton(Symbol.RIGHT,"Next day",GHOST,()->changeDay(1)),BorderLayout.EAST);
        dayLabel.setHorizontalAlignment(SwingConstants.CENTER);controls.add(dayLabel);
        planner.add(controls,BorderLayout.NORTH);scroll(agenda,true);
        planner.add(agenda);schedule.add(planner);

        GridBagConstraints c=new GridBagConstraints();
        c.fill=GridBagConstraints.BOTH;c.insets=new Insets(0,4,2,4);
        for(Card card:List.of(averages,rate,marks,schedule)){
            card.setPreferredSize(new Dimension());card.setMinimumSize(new Dimension());
        }
        c.gridx=0;c.gridy=0;c.weightx=.39;c.weighty=.5;grid.add(averages,c);
        c.gridx=1;c.weightx=.27;grid.add(rate,c);
        c.gridx=0;c.gridy=1;c.gridwidth=2;c.weightx=.66;grid.add(marks,c);
        c.gridx=2;c.gridy=0;c.gridwidth=1;c.gridheight=2;c.weightx=.34;c.weighty=1;grid.add(schedule,c);
        add(grid);
    }
    private Card widget(String heading,String link,boolean dark) {
        Card card=new Card(new BorderLayout(0,9),dark?Finish.SMOKE:Finish.FROST,30);
        card.setBorder(new EmptyBorder(21,26,21,26));
        JPanel row=panel(new BorderLayout());
        row.add(label(heading,21,true,dark?WHITE:INK));
        Pill jump=iconButton(Symbol.OPEN,"Open "+link,dark?GHOST:LIGHT,()->open.accept(link));
        jump.setPreferredSize(new Dimension(32,32));
        row.add(jump,BorderLayout.EAST);card.add(row,BorderLayout.NORTH);
        return card;
    }
    void update(OverviewData data) {
        for(int i=0;i<counts.length;i++)counts[i].setText(data.totals().get(i).toString());
        detail.setText("All academic years");
        chart.courses=data.courses();ring.total=data.graded();ring.passed=data.passed();
        recent.removeAll();
        for(var m:data.recent()) {
            JPanel line=panel(new GridBagLayout());
            line.setBorder(BorderFactory.createMatteBorder(1,0,0,0,LINE));
            GridBagConstraints c=new GridBagConstraints();c.fill=GridBagConstraints.HORIZONTAL;
            c.weightx=.39;
            JLabel person=label(m.student(),14,true,INK);
            person.setIcon(new Initials(m.student(),25));person.setIconTextGap(10);
            person.setPreferredSize(new Dimension(0,30));person.setToolTipText(m.student());
            line.add(person,c);
            c.weightx=.16;
            JLabel code=label(m.code(),13,true,SUB);code.setPreferredSize(new Dimension(0,24));
            code.setToolTipText(m.code());line.add(code,c);
            c.weightx=.15;JLabel type=label(m.assessment(),12,true,SUB);
            type.setPreferredSize(new Dimension(0,24));line.add(type,c);
            c.weightx=.18;
            JLabel date=label(m.date().format(DateTimeFormatter.ofPattern("d MMM yyyy",Locale.ENGLISH)),13,false,SUB);
            date.setPreferredSize(new Dimension(0,24));line.add(date,c);
            c.weightx=.12;
            JLabel score=label(m.grade(),15,true,INK);score.setHorizontalAlignment(SwingConstants.RIGHT);
            score.setPreferredSize(new Dimension(0,24));line.add(score,c);
            recent.add(line);
        }
        if(data.recent().isEmpty())recent.add(label("No grades recorded yet.",14,false,SUB));
        week=data.schedule();changeDay(0);revalidate();repaint();
    }
    void failed(){detail.setText("Refresh to retry");}

    void changeDay(int delta) {
        day=Math.floorMod(day+delta,DAYS.size());
        String chosen=DAYS.get(day);dayLabel.setText(chosen);
        sessions.removeAll();
        for(var s:week) if(s.day().equals(chosen)) {
            JPanel line=panel(new BorderLayout(13,0));
            line.setBorder(new EmptyBorder(6,1,6,1));line.setPreferredSize(new Dimension(0,68));
            JPanel times=panel(new GridLayout(2,1));
            times.add(label(s.start().toString(),14,true,GOLD));
            times.add(label(s.end().toString(),12,false,alpha(WHITE,180)));
            line.add(times,BorderLayout.WEST);
            JPanel info=panel(new GridLayout(2,1));
            info.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,2,0,0,alpha(GOLD,148)),pad(0,14)));
            JLabel title=label(s.title(),14,true,WHITE);title.setToolTipText(s.title());info.add(title);
            String location=s.type()+"   ·   "+s.room();
            JLabel place=label(location,12,false,alpha(WHITE,197));place.setToolTipText(location);info.add(place);
            line.add(info);sessions.add(line);
        }
        if(sessions.getComponentCount()==0)sessions.add(label("No sessions scheduled.",14,false,WHITE));
        agenda.getViewport().setViewPosition(new Point());sessions.revalidate();sessions.repaint();
    }

    private static final class BarChart extends JComponent {
        List<OverviewData.Course> courses=List.of();
        BarChart(){
            setToolTipText("Mean out of 20 for the six courses with the most results, across all academic years");
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g=graphics(graphics);
            int w=getWidth(),h=getHeight();
            g.setColor(SUB);g.setFont(font(13,false));
            if(courses.isEmpty()){g.drawString("No graded courses",0,h/2);g.dispose();return;}
            double peak=courses.stream().mapToDouble(OverviewData.Course::mean).max().orElse(0);
            int plot=h-50;
            int cell=w/courses.size();
            for(int i=0;i<courses.size();i++) {
                var course=courses.get(i);
                int center=w/2+(2*i+1-courses.size())*cell/2;
                int height=(int)Math.round(course.mean()/20*plot);
                boolean best=course.mean()==peak;
                g.setColor(alpha(INK,22));g.fillRoundRect(center-8,21,16,plot,16,16);
                g.setColor(best?new Color(0xFFCF40):INK);
                g.fillRoundRect(center-8,21+plot-height,16,height,16,16);
                g.setColor(INK);g.setFont(font(13,true));
                String value=String.format(Locale.ROOT,"%.2f",course.mean());
                g.drawString(value,center-g.getFontMetrics().stringWidth(value)/2,14);
                g.setFont(font(11,true));g.setColor(SUB);
                String code=course.code();
                if(g.getFontMetrics().stringWidth(code)>cell-3) code=code.substring(0,Math.min(code.length(),4))+"…";
                g.drawString(code,center-g.getFontMetrics().stringWidth(code)/2,h-7);
            }
            g.dispose();
        }
    }
    private static final class Rate extends JComponent {
        int total,passed;
        Rate(){setToolTipText("Share of weighted course results at or above 10 out of 20, across all years");}
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g=graphics(graphics);
            double rate=total==0?0:(double)passed/total;
            int w=getWidth(),h=getHeight(),d=Math.min(w-35,h-46);
            int x=(w-d)/2,y=10;
            g.setStroke(new BasicStroke(Math.max(9,d*.115f),BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setColor(alpha(INK,26));g.drawOval(x,y,d,d);
            g.setPaint(new GradientPaint(x,y,new Color(0xFFE68A),x+d,y+d,new Color(0xFFC529)));
            if(passed>0)g.drawArc(x,y,d,d,90,-(int)Math.round(rate*360));
            g.setColor(INK);g.setFont(font(Math.min(37,Math.max(20,d/4)),true));
            String percent=total==0?"—":Math.round(rate*100)+"%";
            g.drawString(percent,(w-g.getFontMetrics().stringWidth(percent))/2,y+d/2+g.getFontMetrics().getAscent()/3);
            String desc=total==0?"No results yet":passed+" of "+total+" course results";
            g.setColor(SUB);g.setFont(font(13,false));
            g.drawString(desc,(w-g.getFontMetrics().stringWidth(desc))/2,h-6);
            g.dispose();
        }
    }
}
