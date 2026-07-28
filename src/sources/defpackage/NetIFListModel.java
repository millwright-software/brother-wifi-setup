package defpackage;

/**
 * Table model for network interface list (no icon column).
 * @deprecated Use ReadOnlyTableModel directly
 */
public class NetIFListModel extends ReadOnlyTableModel {
    NetIFListModel(String[] title) {
        super(title); // No icon column
    }
}
