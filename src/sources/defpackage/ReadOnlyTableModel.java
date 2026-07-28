package defpackage;

import javax.swing.ImageIcon;
import javax.swing.table.DefaultTableModel;

/**
 * Generic read-only table model for JTable displays.
 * Consolidates NetworkListModel, DeviceListModel, and NetIFListModel.
 */
public class ReadOnlyTableModel extends DefaultTableModel {
    private final int iconColumn;

    /**
     * Creates a read-only table model with no icon column.
     */
    public ReadOnlyTableModel(String[] headers) {
        this(headers, -1);
    }

    /**
     * Creates a read-only table model with optional icon column.
     * @param headers Column header titles
     * @param iconColumn Column index that contains ImageIcons, or -1 for none
     */
    public ReadOnlyTableModel(String[] headers, int iconColumn) {
        super(headers, 0);
        this.iconColumn = iconColumn;
    }

    @Override
    public Class<?> getColumnClass(int c) {
        if (c == iconColumn) {
            return ImageIcon.class;
        }
        return String.class;
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        return false;
    }

    /**
     * Removes all rows from the table.
     */
    public void removeAll() {
        while (getRowCount() > 0) {
            removeRow(0);
        }
    }
}
