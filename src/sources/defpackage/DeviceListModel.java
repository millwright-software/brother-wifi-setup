package defpackage;

/**
 * Table model for device list (no icon column).
 * @deprecated Use ReadOnlyTableModel directly
 */
public class DeviceListModel extends ReadOnlyTableModel {
    DeviceListModel(String[] title) {
        super(title); // No icon column
    }
}
