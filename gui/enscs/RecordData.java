package enscs;

import javax.swing.table.DefaultTableModel;
import java.util.*;

/** Prepare the read-only model on its database thread before handing it to Swing. */
record RecordData(DefaultTableModel model, int filterColumn, String[] choices, String[] searchable) {
    private static final Set<String> FILTERS=Set.of("Level","Semester","Academic year","Building",
        "Rank","Day","Assessment");

    static RecordData prepare(DefaultTableModel model,boolean editable) {
        // Editable pages keep a hidden primary key. It must never match a search.
        int first=editable?1:0;
        int filter=-1;
        for(int col=first;col<model.getColumnCount();col++) {
            if(FILTERS.contains(model.getColumnName(col))) {filter=col;break;}
        }
        SortedSet<String> values=new TreeSet<>();
        String[] text=new String[model.getRowCount()];
        StringBuilder row=new StringBuilder();
        for(int i=0;i<text.length;i++) {
            if(filter>=0)values.add(Objects.toString(model.getValueAt(i,filter),""));
            row.setLength(0);
            for(int j=first;j<model.getColumnCount();j++) {
                // Separate fields so that a substring cannot straddle two columns.
                row.append(Objects.toString(model.getValueAt(i,j),"")).append('\0');
            }
            text[i]=row.toString().toLowerCase(Locale.ROOT);
        }
        List<String> choices=new ArrayList<>();
        if(filter>=0) {
            String column=model.getColumnName(filter);
            choices.add(column.equals("Academic year")?"All academic years":"All "+column.toLowerCase(Locale.ROOT)+"s");
            choices.addAll(values);
        }
        return new RecordData(model,filter,choices.toArray(String[]::new),text);
    }
}
