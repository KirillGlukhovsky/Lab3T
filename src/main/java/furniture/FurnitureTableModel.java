package furniture;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

public class FurnitureTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "ID", "Тип", "Модель", "Материал", "Предметов", "Цена", "Дата выпуска"
    };

    private List<FurnitureSet> rows = new ArrayList<>();

    public void setItems(List<FurnitureSet> items) {
        this.rows = new ArrayList<>(items);
        fireTableDataChanged();
    }

    public FurnitureSet getItemAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= rows.size()) {
            return null;
        }
        return rows.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        FurnitureSet s = rows.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return s.getId();
            case 1:
                return s.getType();
            case 2:
                return s.getModel();
            case 3:
                return s.getMaterial();
            case 4:
                return s.getPiecesCount();
            case 5:
                return String.format(Locale.US, "%.2f", s.getPrice());
            case 6:
                return Validator.formatDate(s.getReleaseDate());
            default:
                return "";
        }
    }
}