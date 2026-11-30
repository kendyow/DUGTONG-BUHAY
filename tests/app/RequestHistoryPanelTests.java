package app;

import java.time.LocalDateTime;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import gui.RequestHistoryPanel;
import model.BloodRequest;
import model.BloodType;
import model.Location;
import model.UrgencyLevel;

/** Checks table display and sorting without opening a window. */
public final class RequestHistoryPanelTests {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Location location = new Location("Batangas City", 13.7565, 121.0583);
            BloodRequest older = BloodRequest.restore("REQ-9001", "TEST-1", BloodType.A_POS,
                    10, UrgencyLevel.URGENT, "Test Hospital", location, "S001",
                    LocalDateTime.of(2024, 12, 1, 9, 0), BloodRequest.Status.OPEN);
            BloodRequest newer = BloodRequest.restore("REQ-9002", "TEST-2", BloodType.O_NEG,
                    2, UrgencyLevel.ROUTINE, "Test Hospital", location, "S001",
                    LocalDateTime.of(2025, 1, 1, 9, 0), BloodRequest.Status.FULFILLED);

            RequestHistoryPanel panel = new RequestHistoryPanel();
            JScrollPane scroll = (JScrollPane) panel.getComponent(1);
            JTable table = (JTable) scroll.getViewport().getView();
            JLabel emptyMessage = (JLabel) panel.getComponent(2);
            panel.setRequests(List.of(older, newer));
            check(!table.isCellEditable(0, 0), "History rows are read-only");
            table.getRowSorter().toggleSortOrder(2);
            check(Integer.valueOf(2).equals(table.getValueAt(0, 2)), "Units sort numerically");
            table.getRowSorter().toggleSortOrder(5);
            check(older.getCreatedAt().equals(table.getValueAt(0, 5)), "Dates sort chronologically");
            panel.setRequests(List.of());
            check(table.getRowCount() == 0 && emptyMessage.isVisible(), "Empty state appears");
            System.out.println("RESULT: 4 passed");
        });
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        System.out.println("PASS  " + message);
    }
}
