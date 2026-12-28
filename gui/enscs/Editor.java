package enscs;

import java.awt.*;
import javax.swing.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import static enscs.ui.Glass.*;

final class Editor extends JPanel {
    final Catalog.Entity entity;
    final List<JComponent> fields=new ArrayList<>();
    Editor(Catalog.Entity entity,SchoolDb.Form data) {
        super(new GridLayout(0,1,0,8));this.entity=entity;
        setOpaque(false);
        for(var f:entity.fields()) {
            JPanel line=panel(new BorderLayout(8,0));
            JLabel l=label(f.label()+(f.kind().equals("date")?" (YYYY-MM-DD)":""),13,true,INK);
            l.setPreferredSize(new Dimension(190,37));line.add(l,BorderLayout.WEST);
            Object value=data.values()[fields.size()];
            JComponent widget;
            if(f.kind().equals("choice")) {
                var combo=new JComboBox<>(f.source().split(","));
                if(value!=null) combo.setSelectedItem(value);widget=combo;
            } else if(f.kind().equals("lookup")) {
                var choices=data.choices().get(f.column());
                var combo=new JComboBox<>(choices.toArray(SchoolDb.Option[]::new));
                for(var o:choices) if(Objects.equals(value,o.key()))combo.setSelectedItem(o);
                widget=combo;
            } else {
                JTextField field=new JTextField(Objects.toString(value,""));widget=field;
            }
            JComponent control=widget;
            if(widget instanceof JComboBox<?> box)combo(box,375,42);
            if(widget instanceof JTextField input)control=field(input,null,"");
            control.setPreferredSize(new Dimension(375,42));l.setLabelFor(widget);
            fields.add(widget);line.add(control);add(line);
        }
    }
    Object[] values() {
        Object[] out=new Object[fields.size()];
        for(int i=0;i<fields.size();i++) {
            JComponent widget=fields.get(i);Catalog.Field f=entity.fields().get(i);
            if(widget instanceof JComboBox<?> box) {
                Object selected=box.getSelectedItem();
                out[i]=selected instanceof SchoolDb.Option o?o.key():selected;
            } else {
                String text=((JTextField)widget).getText().strip();
                if(!text.isBlank()) try {
                    out[i]=switch(f.kind()) {
                        case "date" -> java.sql.Date.valueOf(LocalDate.parse(text));
                        case "integer" -> Integer.valueOf(text);
                        case "decimal" -> new BigDecimal(text.replace(',','.'));
                        default -> text;
                    };
                } catch(NumberFormatException | java.time.DateTimeException ex) {
                    throw new IllegalArgumentException("Check "+f.label()+".");
                }
            }
            if(out[i]==null && !f.optional()) throw new IllegalArgumentException(f.label()+" is required.");
        }
        if(entity==Catalog.GRADES && ("TP".equals(out[1])!=(out[2]!=null)))
            throw new IllegalArgumentException("Select a practical for TP assessments only.");
        return out;
    }
}
