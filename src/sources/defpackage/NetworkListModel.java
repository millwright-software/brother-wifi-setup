package defpackage;

/**
 * Table model for WiFi network list (column 0 = signal icon).
 * @deprecated Use ReadOnlyTableModel directly with iconColumn=0
 */
public class NetworkListModel extends ReadOnlyTableModel {
    NetworkListModel(String[] title) {
        super(title, 0); // Column 0 contains signal strength icons
    }
}
