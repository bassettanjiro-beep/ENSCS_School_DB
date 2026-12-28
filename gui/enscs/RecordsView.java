package enscs;

import enscs.ui.Symbol;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import static enscs.ui.Glass.*;
import static enscs.ui.Glass.Style.*;

/** Search, sort and edit a result set. Row identities stay in the model, hidden from the table. */
final class RecordsView extends JPanel {
    final JLabel title=label("",35,true,INK),description=label("",14,false,SUB),
        count=label("",13,true,SUB),status=label("",13,false,SUB);
    final JTextField search=new JTextField();
    final JComboBox<String> filter=new JComboBox<>();
    final JTable table=new JTable() {
        @Override public boolean getScrollableTracksViewportWidth() {
            return getParent()!=null && getPreferredScrollableViewportSize().width<=getParent().getWidth();
        }
    };
    final JScrollPane scroll=new JScrollPane(table);
    final JButton edit,delete,add;
    final JPanel section=row(4);
    final Map<String,String> reports;
    final JComboBox<String> reportList;
    Catalog.Page current;
    TableRowSorter<DefaultTableModel> sorter;
    int filterColumn=-1;
    Runnable reload=()->{};
    Consumer<Integer> modify=id->{};
    Consumer<Integer> remove=id->{};

    RecordsView(Map<String,String> reports) {
        super(new BorderLayout(0,21));setOpaque(false);
        this.reports=reports;reportList=new JComboBox<>(reports.keySet().toArray(String[]::new));
        JPanel headings=panel(new BorderLayout(0,6));headings.setBorder(pad(0,7));
        JPanel line=panel(new BorderLayout());line.add(title);line.add(section,BorderLayout.EAST);
        headings.add(line,BorderLayout.NORTH);headings.add(description);add(headings,BorderLayout.NORTH);

        Card card=new Card(new BorderLayout(0,16));
        card.setBorder(new EmptyBorder(23,23,23,23));add(card);
        JPanel tools=panel(new BorderLayout());
        JPanel find=field(search,Symbol.SEARCH,"Search records");
        find.setPreferredSize(new Dimension(253,42));search.setToolTipText("Search any visible column");
        search.getAccessibleContext().setAccessibleName("Search records");
        combo(filter,209,42);filter.addActionListener(e->applyFilter());
        filter.getAccessibleContext().setAccessibleName("Filter records");
        tools.add(row(5,find,filter),BorderLayout.WEST);
        add=new Pill("Add",Symbol.PLUS,DARK,()->modify.accept(null));
        edit=new Pill("Edit",Symbol.EDIT,LIGHT,()->modify.accept(selectedId()));
        delete=new Pill("Delete",Symbol.DELETE,DANGER,()->remove.accept(selectedId()));
        tools.add(row(6,edit,delete,add,iconButton(Symbol.REFRESH,"Refresh records",LIGHT,()->reload.run())),BorderLayout.EAST);
        card.add(tools,BorderLayout.NORTH);
        configureTable();card.add(scroll);
        JPanel foot=panel(new BorderLayout());foot.setBorder(pad(0,10));
        foot.add(count,BorderLayout.WEST);foot.add(status,BorderLayout.EAST);card.add(foot,BorderLayout.SOUTH);
        search.getDocument().addDocumentListener(new DocumentListener(){
            public void changedUpdate(DocumentEvent e){applyFilter();}
            public void insertUpdate(DocumentEvent e){applyFilter();}
            public void removeUpdate(DocumentEvent e){applyFilter();}
        });
        combo(reportList,296,42);
        reportList.getAccessibleContext().setAccessibleName("Report");
        reportList.addActionListener(e->{if(current==null) {search.setText("");clearTable();reload.run();}});
    }

    private void configureTable() {
        table.setRowHeight(54);table.setFont(font(14,false));table.setForeground(INK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));table.setSelectionBackground(new Color(0xFFE690));
        table.setSelectionForeground(INK);table.setFillsViewportHeight(true);table.setOpaque(false);
        table.getSelectionModel().addListSelectionListener(e->selection());
        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                if(e.getClickCount()==2 && edit.isEnabled() && table.rowAtPoint(e.getPoint())>=0)
                    modify.accept(selectedId());
            }
        });
        JTableHeader header=table.getTableHeader();header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0,41));header.setFont(font(13,true));
        header.setOpaque(false);scroll.setColumnHeaderView(header);
        TableCellRenderer base=header.getDefaultRenderer();
        header.setDefaultRenderer((t,value,sel,focus,r,c)->{
            JLabel h=(JLabel)base.getTableCellRendererComponent(t,value,sel,focus,r,c);
            h.setHorizontalAlignment(SwingConstants.LEFT);h.setBorder(pad(0,14));h.setOpaque(true);
            h.setBackground(new Color(0xEFEFE7));h.setForeground(SUB);
            return h;
        });
        scroll(scroll,false);scroll.getColumnHeader().setOpaque(false);
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
    }
    void open(Catalog.Page p,List<String> links,Consumer<String> navigate) {
        current=p;status.setText(" ");clearTable();search.setText("");
        title.setText(p==null?"Query dashboard":p.title());
        description.setText(p==null?"Select a report to run it on the latest school records.":p.description());
        section.removeAll();
        if(p==null) {
            section.add(reportList);
            section.add(new Pill("Run report",Symbol.ARROW,DARK,()->reload.run()));
        } else if(links.size()>1) {
            for(String name:links) {
                Pill b=new Pill(name,null,LIGHT,()->navigate.accept(name));
                b.setSelected(name.equals(p.title()));section.add(b);
            }
        }
        boolean writable=p!=null && p.editor()!=null;
        add.setVisible(writable);edit.setVisible(writable);delete.setVisible(writable);
        selection();revalidate();repaint();reload.run();
    }
    private void clearTable() {
        sorter=null;table.setRowSorter(null);table.setModel(SchoolDb.table(new String[0]));
        filter.setVisible(false);filter.removeAllItems();count.setText("");
        scroll.getViewport().setViewPosition(new Point());
    }
    String sql(){return current==null?reports.get(reportList.getSelectedItem()):current.sql();}
    Integer selectedId() {
        int row=table.getSelectedRow();
        return row<0?null:(Integer)table.getModel().getValueAt(table.convertRowIndexToModel(row),0);
    }
    void selection() {
        boolean picked=edit.isVisible() && table.getSelectedRow()>=0;
        edit.setEnabled(picked);delete.setEnabled(picked);
    }
    void showRows(DefaultTableModel model) {
        sorter=null;table.setRowSorter(null);table.setModel(model);
        boolean writable=current!=null && current.editor()!=null;
        if(writable) table.removeColumn(table.getColumnModel().getColumn(0));
        sorter=new TableRowSorter<>(model);table.setRowSorter(sorter);
        filterColumn=-1;
        String last=(String)filter.getSelectedItem();filter.removeAllItems();
        int width=0;
        for(int i=0;i<table.getColumnCount();i++) {
            TableColumn c=table.getColumnModel().getColumn(i);String key=c.getHeaderValue().toString();
            int col=c.getModelIndex();
            int pixels=key.length()*9+38;
            for(int j=0;j<model.getRowCount();j++)
                pixels=Math.max(pixels,table.getFontMetrics(table.getFont()).stringWidth(Objects.toString(model.getValueAt(j,col),""))+32);
            if(Cell.PERSON.contains(key))pixels+=44;
            pixels=Math.min(pixels,420);c.setPreferredWidth(pixels);width+=pixels;
            c.setCellRenderer(new Cell());
            if(filterColumn==-1 && Set.of("Level","Semester","Academic year","Building","Rank","Day","Assessment").contains(key))
                filterColumn=col;
        }
        table.setPreferredScrollableViewportSize(new Dimension(width,350));
        if(filterColumn!=-1) {
            TreeSet<String> items=new TreeSet<>();
            for(int i=0;i<model.getRowCount();i++)items.add(String.valueOf(model.getValueAt(i,filterColumn)));
            String column=model.getColumnName(filterColumn);
            filter.addItem(switch(column) {
                case "Academic year" -> "All academic years";
                case "Day" -> "All days";
                default -> "All "+column.toLowerCase(Locale.ROOT)+"s";
            });
            items.forEach(filter::addItem);if(last!=null && items.contains(last))filter.setSelectedItem(last);
        }
        filter.setVisible(filterColumn!=-1);applyFilter();selection();revalidate();
    }
    void applyFilter() {
        if(sorter==null)return;
        String phrase=search.getText().strip().toLowerCase(Locale.ROOT);
        String chosen=filter.getSelectedIndex()>0?(String)filter.getSelectedItem():null;
        int start=current!=null && current.editor()!=null?1:0;
        sorter.setRowFilter(new RowFilter<>() {
            public boolean include(Entry<? extends DefaultTableModel,? extends Integer> r) {
                if(chosen!=null && !chosen.equals(r.getStringValue(filterColumn)))return false;
                for(int i=start;i<r.getValueCount();i++)
                    if(r.getStringValue(i).toLowerCase(Locale.ROOT).contains(phrase))return true;
                return false;
            }
        });
        int n=table.getRowCount();
        count.setText(n==0?"No matching records":n+" of "+table.getModel().getRowCount()+" records");
    }

    private static final class Cell extends DefaultTableCellRenderer {
        static final Set<String> PERSON=Set.of("Student","Student name","Teacher","Supervisor");
        static final Set<String> TAG=Set.of("Level","Semester","Assessment","Session","Rank");
        static final Set<String> SCORE=Set.of("Grade","Average","GPA","Mean","Semester gpa");
        private Color badge;
        private boolean highlight;
        @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean sel,boolean focus,int row,int col) {
            super.getTableCellRendererComponent(t,value,sel,focus,row,col);
            String name=t.getColumnName(col);
            boolean person=PERSON.contains(name),tag=TAG.contains(name);
            boolean mark=SCORE.contains(name) && value instanceof Number;
            String text=Objects.toString(value,"");
            setIcon(person?new Initials(text,32):null);setIconTextGap(10);
            setFont(font(tag?12:14,col==0 || mark || person || tag));
            badge=tag?new Color(0xF7E9B8):null;
            setForeground(INK);
            if(mark && ((Number)value).doubleValue()<10)setForeground(RED);
            highlight=sel;
            setOpaque(false);setBorder(new EmptyBorder(0,tag?24:14,0,4));
            setToolTipText(text);return this;
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g=graphics(graphics);
            if(highlight){g.setColor(new Color(0xFFE695));g.fillRect(0,0,getWidth(),getHeight());}
            if(badge!=null) {
                g.setColor(highlight?CREAM:badge);
                g.fillRoundRect(14,(getHeight()-25)/2,g.getFontMetrics(getFont()).stringWidth(getText())+20,25,25,25);
            }
            g.setColor(LINE);g.drawLine(0,getHeight()-1,getWidth(),getHeight()-1);
            super.paintComponent(g);g.dispose();
        }
    }
}
