package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import model.BloodRequest;

/** Displays a read-only list of hospital blood requests. */
public class RequestHistoryPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    private final DefaultTableModel tableModel;
    private final JLabel emptyMessage;

    public RequestHistoryPanel() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Hospital request history");
        add(title, BorderLayout.NORTH);

        String[] columns = {
            "Request ID",
            "Blood type",
            "Units",
            "Urgency",
            "Status",
            "Created"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 2) {
                    return Integer.class;
                }
                if (column == 5) {
                    return LocalDateTime.class;
                }
                return String.class;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                String date = value instanceof LocalDateTime ? ((LocalDateTime) value).format(DATE_FORMAT) : "";
                return super.getTableCellRendererComponent(source, date, selected, focused, row, column);
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        emptyMessage = new JLabel("No requests to display.");
        add(emptyMessage, BorderLayout.SOUTH);
    }

    /** Replaces the rows with the supplied requests. */
    public void setRequests(List<BloodRequest> requests) {
        tableModel.setRowCount(0);

        for (BloodRequest request : requests) {
            tableModel.addRow(new Object[] {
                request.getRequestId(),
                request.getBloodTypeNeeded().toString(),
                request.getUnitsNeeded(),
                request.getUrgency().toString(),
                request.getStatus().toString(),
                request.getCreatedAt()
            });
        }

        emptyMessage.setVisible(requests.isEmpty());
    }
}
