// HODApprovalPanel.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.RowFilter;
import java.awt.*;
import java.util.List;

public class HODApprovalPanel extends JPanel {

    private final MainPortal main;
    private JTable table;
    private DefaultTableModel model;
    private JLabel statusLabel;

    public HODApprovalPanel(MainPortal main) {
        this.main = main;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // ===== TOP PANEL WITH LOGO =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JButton backBtn = createStyledButton("← Back", new Color(100, 130, 200));
        backBtn.addActionListener(e -> main.showPage("ADMIN_DASH"));
        topPanel.add(backBtn, BorderLayout.WEST);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("HEAD OF DEPARTMENT APPROVAL", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(0, 70, 140));
        titlePanel.add(title, BorderLayout.CENTER);

        statusLabel = new JLabel("0 pending requests", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));
        titlePanel.add(statusLabel, BorderLayout.SOUTH);

        topPanel.add(titlePanel, BorderLayout.CENTER);

        try {
            ImageIcon icon = new ImageIcon("OrientLogo.png");
            if (icon.getIconWidth() > 0) {
                Image img = icon.getImage().getScaledInstance(100, 35, Image.SCALE_SMOOTH);
                JLabel logoLabel = new JLabel(new ImageIcon(img));
                topPanel.add(logoLabel, BorderLayout.EAST);
            }
        } catch (Exception e) {
            // ignore
        }

        add(topPanel, BorderLayout.NORTH);

        // ===== ENHANCED TABLE =====
        String[] cols = {"Request ID", "Employee", "From", "To", "Purpose",
                         "Status", "HOD", "COO"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
            @Override
            public Class<?> getColumnClass(int column) { return String.class; }
        };

        table = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer,
                                             int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    String hodStatus = (String) getValueAt(row, 6); // HOD column
                    Color bg = Color.WHITE;

                    if ("Approved".equals(hodStatus)) {
                        bg = new Color(220, 255, 220);
                    } else if ("Rejected".equals(hodStatus)) {
                        bg = new Color(255, 220, 220);
                    } else if ("Pending".equals(hodStatus)) {
                        bg = new Color(255, 255, 200);
                        c.setFont(getFont().deriveFont(Font.BOLD));
                    }
                    c.setBackground(bg);
                }
                return c;
            }
        };

        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(200, 220, 255));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(0, 90, 160));
        header.setForeground(Color.BLACK);
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 25, 20, 25),
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1)
        ));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // ===== BUTTON PANEL =====
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setBackground(new Color(245, 247, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(245, 247, 250));
        JLabel infoLabel = new JLabel("Select a request and choose action:");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel.setForeground(new Color(100, 100, 100));
        infoPanel.add(infoLabel);
        buttonPanel.add(infoPanel, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionPanel.setBackground(new Color(245, 247, 250));

        JButton approveBtn = createActionButton("✓ Approve", new Color(70, 150, 70), "Approved");
        JButton rejectBtn  = createActionButton("✗ Reject", new Color(220, 80, 80), "Rejected");
        JButton refreshBtn = createActionButton("🔄 Refresh", new Color(100, 130, 200), "refresh");
        JButton viewBtn    = createActionButton("👁️ View Details", new Color(255, 140, 0), "details");

        actionPanel.add(approveBtn);
        actionPanel.add(rejectBtn);
        actionPanel.add(viewBtn);
        actionPanel.add(refreshBtn);

        buttonPanel.add(actionPanel, BorderLayout.EAST);
        add(buttonPanel, BorderLayout.SOUTH);

        loadRequestsForHOD();
    }

    // ===== DB LOAD: use DatabaseOperations =====
    private void loadRequestsForHOD() {
        model.setRowCount(0);

        // Use DB helper that returns requests needing HOD action.
        // You should implement this in DatabaseOperations if not present yet,
        // or temporarily reuse getAllRequests() and filter by status in Java. [file:1]
        List<String[]> list = DatabaseOperations.getAllRequests();

        int pendingCount = 0;
        for (String[] r : list) {
            // r: [requestId, empId, empName, date, from, to, purpose,
            //     status, hodStatus, cooStatus, vehicleName, driverName] [file:1]
            String requestId = r[0];
            String empId     = r[1];
            String empName   = r[2];
            String from      = r[4];
            String to        = r[5];
            String purpose   = r[6];
            String status    = r[7];
            String hod       = r[8];
            String coo       = r[9];

            // Only show rows where HOD approval is required (not "Not Required")
            if (!"Not Required".equals(hod)) {
                model.addRow(new Object[]{
                        requestId,
                        empId + " - " + empName,
                        truncateText(from, 15),
                        truncateText(to, 15),
                        truncateText(purpose, 25),
                        status,
                        hod,
                        coo
                });

                if ("Pending".equals(hod)) {
                    pendingCount++;
                }
            }
        }

        statusLabel.setText(pendingCount + " pending request(s) | " + model.getRowCount() + " total");

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No requests requiring HOD approval found.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private JButton createActionButton(String text, Color color, String action) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        switch (action) {
            case "Approved":
                btn.addActionListener(e -> handleDecision("Approved"));
                break;
            case "Rejected":
                btn.addActionListener(e -> handleDecision("Rejected"));
                break;
            case "refresh":
                btn.addActionListener(e -> loadRequestsForHOD());
                break;
            case "details":
                btn.addActionListener(e -> showRequestDetails());
                break;
        }
        return btn;
    }

    // ===== DB UPDATE: HOD decision =====
    private void handleDecision(String decision) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a request first.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        String reqId = (String) model.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to " + decision.toLowerCase() +
                        " request " + reqId + "?",
                "Confirm " + decision,
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        // Compute new status strings for DB
        String newStatus;
        String hodStatus = decision;
        String cooStatus = null; // unchanged here

        if ("Approved".equals(decision)) {
            // If COO approval is required, overall status becomes Waiting for COO
            newStatus = "Waiting for COO Approval";
        } else {
            newStatus = "Rejected by HOD";
        }

        // HOD uses role "HOD" and approver id is the logged‑in employee id
        String approverId = main.getCurrentEmployeeId();
        boolean ok = DatabaseOperations.updateRequestStatus(
                reqId,
                newStatus,
                hodStatus,
                cooStatus,
                approverId,
                "HOD"
        ); // writes to DB tables [file:1]

        if (!ok) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update request status in database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Request " + reqId + " has been " +
                        decision.toLowerCase() + " by HOD.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

        loadRequestsForHOD();
    }

    private void showRequestDetails() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a request to view details.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        String reqId    = (String) model.getValueAt(modelRow, 0);
        String employee = (String) model.getValueAt(modelRow, 1);
        String from     = (String) model.getValueAt(modelRow, 2);
        String to       = (String) model.getValueAt(modelRow, 3);
        String purpose  = (String) model.getValueAt(modelRow, 4);
        String status   = (String) model.getValueAt(modelRow, 5);
        String hod      = (String) model.getValueAt(modelRow, 6);
        String coo      = (String) model.getValueAt(modelRow, 7);

        String details = "Request Details: " + reqId + "\n\n" +
                "Employee: " + employee + "\n" +
                "From: " + from + "\n" +
                "To: " + to + "\n" +
                "Purpose: " + purpose + "\n" +
                "Status: " + status + "\n" +
                "HOD Approval: " + hod + "\n" +
                "COO Approval: " + coo + "\n";

        JOptionPane.showMessageDialog(this,
                details, "Request Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private String truncateText(String text, int maxLength) {
        if (text == null) return "-";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    private String nullToDash(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s.trim();
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}