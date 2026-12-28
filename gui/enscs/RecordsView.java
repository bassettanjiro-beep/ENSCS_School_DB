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
    private RecordData rows;
    private boolean loading;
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
        reportList.addActionListener(e->{if(current==null) {clearTable();search.setText("");reload.run();}});
    }

    private void configureTable() {
        table.setRowHeight(54);table.setFont(font(14,false));table.setForeground(INK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));table.setSelectionBackground(SELECTED);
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
            h.setBackground(new Color(0xE4F1ED));h.setForeground(SUB);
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
    void loading() {
        loading=true;
        status.setText("Loading…");
        selection();
    }
    void failed() {
        loading=false;
        status.setText("Could not load records");
        selection();
    }
    private void clearTable() {
        rows=null;sorter=null;table.setRowSorter(null);table.setModel(SchoolDb.table(new String[0]));
        filter.setVisible(false);filter.removeAllItems();count.setText("");
        scroll.getViewport().setViewPosition(new Point());
    }
    String sql(){return current==null?reports.get(reportList.getSelectedItem()):current.sql();}
    Integer selectedId() {
        int row=table.getSelectedRow();
        return row<0?null:(Integer)table.getModel().getValueAt(table.convertRowIndexToModel(row),0);
    }
    void selection() {
        add.setEnabled(!loading);
        boolean picked=!loading && edit.isVisible() && table.getSelectedRow()>=0;
        edit.setEnabled(picked);delete.setEnabled(picked);
    }
    void showRows(RecordData data) {
        loading=false;
        rows=data;
        var model=data.model();
        sorter=null;table.setRowSorter(null);table.setModel(model);
        boolean writable=current!=null && current.editor()!=null;
        if(writable)table.removeColumn(table.getColumnModel().getColumn(0));
        String last=(String)filter.getSelectedItem();
        int width=0;
        FontMetrics metrics=table.getFontMetrics(table.getFont());
        for(int i=0;i<table.getColumnCount();i++) {
            TableColumn c=table.getColumnModel().getColumn(i);
            String key=c.getHeaderValue().toString();
            int col=c.getModelIndex(),pixels=key.length()*9+38;
            // Bound font measurement on the EDT, including for very large reports.
            int sample=Math.min(model.getRowCount(),200);
            for(int j=0;j<sample;j++) {
                int row=sample<=1?0:(int)((long)j*(model.getRowCount()-1)/(sample-1));
                pixels=Math.max(pixels,metrics.stringWidth(Objects.toString(model.getValueAt(row,col),""))+32);
            }
            if(Cell.PERSON.contains(key))pixels+=44;
            pixels=Math.min(pixels,420);c.setPreferredWidth(pixels);width+=pixels;
            c.setCellRenderer(new Cell());
        }
        table.setPreferredScrollableViewportSize(new Dimension(width,350));
        filter.setModel(new DefaultComboBoxModel<>(data.choices()));
        if(last!=null)filter.setSelectedItem(last);
        filter.setVisible(data.filterColumn()>=0);
        // Attach the sorter only after the controls have their final values.
        sorter=new TableRowSorter<>(model);table.setRowSorter(sorter);
        applyFilter();selection();revalidate();
    }
    void applyFilter() {
        if(sorter==null)return;
        String phrase=search.getText().strip().toLowerCase(Locale.ROOT);
        String chosen=filter.getSelectedIndex()>0?(String)filter.getSelectedItem():null;
        if(phrase.isEmpty() && chosen==null) {
            if(sorter.getRowFilter()!=null)sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(new RowFilter<>() {
                public boolean include(Entry<? extends DefaultTableModel,? extends Integer> r) {
                    return (chosen==null || chosen.equals(r.getStringValue(rows.filterColumn())))
                        && rows.searchable()[r.getIdentifier()].contains(phrase);
                }
            });
        }
        int n=table.getRowCount();
        count.setText(n==0?"No matching records":n+" of "+table.getModel().getRowCount()+" records");
    }

    private static final class Cell extends DefaultTableCellRenderer {
        static final Set<String> PERSON=Set.of("Student","Student name","Teacher","Supervisor");
        static final Set<String> TAG=Set.of("Level","Semester","Assessment","Session","Rank");
        static final Set<String> SCORE=Set.of("Grade","Average","GPA","Mean","Semester gpa");
        private static final Color BADGE=new Color(0xD5EEE6);
        private static final EmptyBorder PLAIN_PAD=new EmptyBorder(0,14,0,4), TAG_PAD=new EmptyBorder(0,24,0,4);
        private static final Font TAG_FONT=font(12,true), STRONG=font(14,true), NORMAL=font(14,false);
        private final Map<String,Initials> people=new LinkedHashMap<>() {
            @Override protected boolean removeEldestEntry(Map.Entry<String,Initials> e){return size()>64;}
        };
        private Color badge;
        private boolean highlight;
        @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean sel,boolean focus,int row,int col) {
            super.getTableCellRendererComponent(t,value,sel,focus,row,col);
            String name=t.getColumnName(col);
            boolean person=PERSON.contains(name),tag=TAG.contains(name);
            boolean mark=SCORE.contains(name) && value instanceof Number;
            String text=Objects.toString(value,"");
            setIcon(person?people.computeIfAbsent(text,nameKey->new Initials(nameKey,32)):null);setIconTextGap(10);
            setFont(tag?TAG_FONT:(col==0 || mark || person)?STRONG:NORMAL);
            badge=tag?BADGE:null;
            setForeground(INK);
            if(mark && ((Number)value).doubleValue()<10)setForeground(RUBY);
            highlight=sel;
            setOpaque(false);setBorder(tag?TAG_PAD:PLAIN_PAD);
            setToolTipText(text);return this;
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g=graphics(graphics);
            if(highlight){g.setColor(SELECTED);g.fillRect(0,0,getWidth(),getHeight());}
            if(badge!=null) {
                g.setColor(highlight?PEARL:badge);
                g.fillRoundRect(14,(getHeight()-25)/2,g.getFontMetrics(getFont()).stringWidth(getText())+20,25,25,25);
            }
            g.setColor(LINE);g.drawLine(0,getHeight()-1,getWidth(),getHeight()-1);
            super.paintComponent(g);g.dispose();
        }
    }
}
