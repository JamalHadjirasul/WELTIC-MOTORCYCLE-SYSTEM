package InternalPages;

import Configuration.ConnectionConfig;
import usersInternalpages.InternalPageFrame;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class SoldMotor extends InternalPageFrame {

    private final DefaultTableModel tableModel;
    private static final String[] COLUMNS = {"ID", "Motor Sold", "Quantity", "Date", "Payment Type", "Pay Via", "Buyer", "Status"};
    private static final java.awt.Color NAVCOLOR = new java.awt.Color(204, 204, 255);
    private static final java.awt.Color BODYCOLOR = new java.awt.Color(153, 204, 255);

    private static void setIconIfPresent(JLabel label, String path) {
        if (label == null || path == null) return;
        java.net.URL url = SoldMotor.class.getResource(path);
        if (url != null) label.setIcon(new javax.swing.ImageIcon(url));
    }

    public SoldMotor() {
        initComponents();
        tableModel = (DefaultTableModel) jTable.getModel();
        tableModel.setColumnIdentifiers(COLUMNS);
        setupPanelListeners();
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refresh(); }
            private void refresh() {
                String t = searchField.getText().trim();
                loadSoldFromDb(t.isEmpty() ? null : t);
            }
        });
        loadSoldFromDb(null);
    }

    private void setupPanelListeners() {
        Cursor hand = new Cursor(Cursor.HAND_CURSOR);
        EditPanel.setCursor(hand);
        EditPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { performEdit(); }
            @Override
            public void mouseEntered(MouseEvent e) { EditPanel.setBackground(NAVCOLOR); }
            @Override
            public void mouseExited(MouseEvent e) { EditPanel.setBackground(BODYCOLOR); }
        });
        SellPanel.setCursor(hand);
        SellPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { performSell(); }
            @Override
            public void mouseEntered(MouseEvent e) { SellPanel.setBackground(NAVCOLOR); }
            @Override
            public void mouseExited(MouseEvent e) { SellPanel.setBackground(BODYCOLOR); }
        });
        AddPanel.setCursor(hand);
        AddPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { performAdd(); }
            @Override
            public void mouseEntered(MouseEvent e) { AddPanel.setBackground(NAVCOLOR); }
            @Override
            public void mouseExited(MouseEvent e) { AddPanel.setBackground(BODYCOLOR); }
        });
        RemovePanel.setCursor(hand);
        RemovePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { performRemove(); }
            @Override
            public void mouseEntered(MouseEvent e) { RemovePanel.setBackground(NAVCOLOR); }
            @Override
            public void mouseExited(MouseEvent e) { RemovePanel.setBackground(BODYCOLOR); }
        });
        ApprovePanel.setCursor(hand);
        ApprovePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { performApprove(); }
            @Override
            public void mouseEntered(MouseEvent e) { ApprovePanel.setBackground(NAVCOLOR); }
            @Override
            public void mouseExited(MouseEvent e) { ApprovePanel.setBackground(BODYCOLOR); }
        });
    }

    private void performApprove() {
        int row = jTable.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a sold record to approve.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object statusVal = tableModel.getValueAt(row, 7);
        String status = statusVal != null ? String.valueOf(statusVal) : "";
        if (!"Pending".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Only pending purchases can be approved. This record is already " + status + ".", "Approve", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Approve this purchase?", "Confirm Approve", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("UPDATE motor_sold SET approval_status = 'Approved' WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Purchase approved.", "Approve", JOptionPane.INFORMATION_MESSAGE);
            loadSoldFromDb(searchField.getText().trim().isEmpty() ? null : searchField.getText().trim());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to approve: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void performEdit() {
        int row = jTable.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a sold record to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        JTextField motorField = new JTextField(String.valueOf(tableModel.getValueAt(row, 1)), 28);
        JTextField qtyField = new JTextField(String.valueOf(tableModel.getValueAt(row, 2)), 10);
        JTextField dateField = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)), 20);
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new javax.swing.JLabel("Motor Sold:"));
        panel.add(motorField);
        panel.add(new javax.swing.JLabel("Quantity:"));
        panel.add(qtyField);
        panel.add(new javax.swing.JLabel("Date:"));
        panel.add(dateField);
        if (JOptionPane.showConfirmDialog(this, panel, "Edit Sold Record", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String motor = motorField.getText().trim();
        if (motor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Motor name is required.", "Edit", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int qty;
        try { qty = Math.max(0, Integer.parseInt(qtyField.getText().trim())); } catch (NumberFormatException e) { qty = 0; }
        String date = dateField.getText().trim();
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("UPDATE motor_sold SET motor_name = ?, quantity = ?, sold_date = ? WHERE id = ?")) {
                ps.setString(1, motor);
                ps.setInt(2, qty);
                ps.setString(3, date.isEmpty() ? null : date);
                ps.setInt(4, id);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Sold record updated.", "Edit", JOptionPane.INFORMATION_MESSAGE);
            loadSoldFromDb(searchField.getText().trim().isEmpty() ? null : searchField.getText().trim());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to update: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void performSell() {
        performAdd();
    }

    private void performAdd() {
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            java.util.List<String> names = new java.util.ArrayList<>();
            java.util.List<Integer> ids = new java.util.ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement("SELECT id, name, quantity FROM motor_inventory WHERE quantity > 0 ORDER BY name");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                    names.add(rs.getString("name") + " (" + rs.getInt("quantity") + " left)");
                }
            }
            if (names.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No motors in inventory to sell.", "Record Sale", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JTextField motorNameField = new JTextField(30);
            JTextField qtyField = new JTextField(10);
            qtyField.setText("1");
            JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
            panel.add(new javax.swing.JLabel("Motor (from inventory):"));
            JPanel comboPanel = new JPanel();
            javax.swing.JComboBox<String> combo = new javax.swing.JComboBox<>(names.toArray(new String[0]));
            combo.setPreferredSize(new java.awt.Dimension(280, 25));
            comboPanel.add(combo);
            panel.add(comboPanel);
            panel.add(new javax.swing.JLabel("Quantity to sell:"));
            panel.add(qtyField);
            if (JOptionPane.showConfirmDialog(this, panel, "Record Sale (ADD / SELL)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            int idx = combo.getSelectedIndex();
            if (idx < 0 || idx >= ids.size()) return;
            int invId = ids.get(idx);
            String displayName = names.get(idx);
            String motorName = displayName.replaceAll(" \\(\\d+ left\\)$", "").trim();
            int toSell;
            try { toSell = Integer.parseInt(qtyField.getText().trim()); if (toSell <= 0) return; } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter a valid quantity.", "Record Sale", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Integer currentQty = null;
            try (PreparedStatement ps = conn.prepareStatement("SELECT quantity FROM motor_inventory WHERE id = ?")) {
                ps.setInt(1, invId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) currentQty = rs.getInt("quantity");
                }
            }
            if (currentQty == null || toSell > currentQty) {
                JOptionPane.showMessageDialog(this, "Not enough quantity in inventory.", "Record Sale", JOptionPane.WARNING_MESSAGE);
                return;
            }
            conn.setAutoCommit(false);
            try (PreparedStatement up = conn.prepareStatement("UPDATE motor_inventory SET quantity = quantity - ? WHERE id = ?")) {
                up.setInt(1, toSell);
                up.setInt(2, invId);
                up.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement("INSERT INTO motor_sold (motor_name, quantity, approval_status) VALUES (?, ?, 'Approved')")) {
                ins.setString(1, motorName);
                ins.setInt(2, toSell);
                ins.executeUpdate();
            }
            conn.commit();
            JOptionPane.showMessageDialog(this, "Sale recorded: " + toSell + " x " + motorName, "Record Sale", JOptionPane.INFORMATION_MESSAGE);
            loadSoldFromDb(searchField.getText().trim().isEmpty() ? null : searchField.getText().trim());
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            JOptionPane.showMessageDialog(this, "Failed to record sale: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
            ConnectionConfig.close(conn);
        }
    }

    private void performRemove() {
        int row = jTable.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a sold record to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Remove this sold record?", "Confirm Remove", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        int id = (Integer) tableModel.getValueAt(row, 0);
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM motor_sold WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Sold record removed.", "Remove", JOptionPane.INFORMATION_MESSAGE);
            loadSoldFromDb(searchField.getText().trim().isEmpty() ? null : searchField.getText().trim());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to remove: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void loadSoldFromDb(String filterByName) {
        tableModel.setRowCount(0);
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            String sql = "SELECT s.id, s.motor_name, s.quantity, s.sold_date, " +
                "COALESCE(s.payment_type, '') AS payment_type, COALESCE(s.payment_channel, '') AS payment_channel, " +
                "COALESCE(u.name, u.username, '') AS buyer, COALESCE(s.approval_status, 'Approved') AS approval_status " +
                "FROM motor_sold s LEFT JOIN users u ON s.passenger_id = u.u_id";
            if (filterByName != null && !filterByName.isEmpty()) {
                sql += " WHERE s.motor_name LIKE ?";
            }
            sql += " ORDER BY s.id DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (filterByName != null && !filterByName.isEmpty()) {
                    ps.setString(1, "%" + filterByName.trim() + "%");
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("motor_name"),
                            rs.getInt("quantity"),
                            rs.getString("sold_date") != null ? rs.getString("sold_date") : "",
                            nullToEmpty(rs.getString("payment_type")),
                            nullToEmpty(rs.getString("payment_channel")),
                            nullToEmpty(rs.getString("buyer")),
                            nullToEmpty(rs.getString("approval_status"))
                        });
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load sold motors: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private void initComponents() {
        mainPanel = new javax.swing.JPanel();
        EditPanel = new javax.swing.JPanel();
        EditIcon = new javax.swing.JLabel();
        EditText = new javax.swing.JLabel();
        SellPanel = new javax.swing.JPanel();
        SellIcon = new javax.swing.JLabel();
        SellText = new javax.swing.JLabel();
        AddPanel = new javax.swing.JPanel();
        AddIcon = new javax.swing.JLabel();
        AddText = new javax.swing.JLabel();
        RemovePanel = new javax.swing.JPanel();
        RemoveIcon = new javax.swing.JLabel();
        RemoveText = new javax.swing.JLabel();
        titleLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(1060, 500));

        mainPanel.setBackground(BODYCOLOR);
        mainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        EditPanel.setBackground(BODYCOLOR);
        EditIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(EditIcon, "/Images/icons8-edit-pencil-50.png");
        EditText.setFont(new java.awt.Font("Bahnschrift", 1, 11));
        EditText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EditText.setText("EDIT");
        javax.swing.GroupLayout EditPanelLayout = new javax.swing.GroupLayout(EditPanel);
        EditPanel.setLayout(EditPanelLayout);
        EditPanelLayout.setHorizontalGroup(
            EditPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(EditIcon, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
            .addComponent(EditText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        EditPanelLayout.setVerticalGroup(
            EditPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EditPanelLayout.createSequentialGroup()
                .addComponent(EditIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(EditText, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanel.add(EditPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 80, 80));

        SellPanel.setBackground(BODYCOLOR);
        SellIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(SellIcon, "/Images/icons8-motorcycle-64.png");
        SellText.setFont(new java.awt.Font("Bahnschrift", 1, 11));
        SellText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        SellText.setText("SELL");
        javax.swing.GroupLayout SellPanelLayout = new javax.swing.GroupLayout(SellPanel);
        SellPanel.setLayout(SellPanelLayout);
        SellPanelLayout.setHorizontalGroup(
            SellPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(SellIcon, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
            .addComponent(SellText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        SellPanelLayout.setVerticalGroup(
            SellPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SellPanelLayout.createSequentialGroup()
                .addComponent(SellIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(SellText, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanel.add(SellPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 80, 80));

        AddPanel.setBackground(BODYCOLOR);
        AddIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(AddIcon, "/Images/icons8-add-user-50.png");
        AddText.setFont(new java.awt.Font("Bahnschrift", 1, 11));
        AddText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        AddText.setText("ADD");
        javax.swing.GroupLayout AddPanelLayout = new javax.swing.GroupLayout(AddPanel);
        AddPanel.setLayout(AddPanelLayout);
        AddPanelLayout.setHorizontalGroup(
            AddPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(AddIcon, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
            .addComponent(AddText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        AddPanelLayout.setVerticalGroup(
            AddPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AddPanelLayout.createSequentialGroup()
                .addComponent(AddIcon, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AddText, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanel.add(AddPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, 80, 80));

        RemovePanel.setBackground(BODYCOLOR);
        RemoveIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(RemoveIcon, "/Images/icons8-remove-user-24.png");
        RemoveText.setFont(new java.awt.Font("Bahnschrift", 1, 11));
        RemoveText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        RemoveText.setText("REMOVE");
        javax.swing.GroupLayout RemovePanelLayout = new javax.swing.GroupLayout(RemovePanel);
        RemovePanel.setLayout(RemovePanelLayout);
        RemovePanelLayout.setHorizontalGroup(
            RemovePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(RemoveIcon, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
            .addComponent(RemoveText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        RemovePanelLayout.setVerticalGroup(
            RemovePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, RemovePanelLayout.createSequentialGroup()
                .addComponent(RemoveIcon, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(RemoveText, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanel.add(RemovePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 310, 80, 80));

        ApprovePanel = new javax.swing.JPanel();
        ApprovePanel.setBackground(BODYCOLOR);
        ApproveIcon = new javax.swing.JLabel();
        ApproveIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(ApproveIcon, "/Images/icons8-edit-pencil-50.png");
        ApproveText = new javax.swing.JLabel();
        ApproveText.setFont(new java.awt.Font("Bahnschrift", 1, 11));
        ApproveText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ApproveText.setText("APPROVE");
        javax.swing.GroupLayout ApprovePanelLayout = new javax.swing.GroupLayout(ApprovePanel);
        ApprovePanel.setLayout(ApprovePanelLayout);
        ApprovePanelLayout.setHorizontalGroup(
            ApprovePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(ApproveIcon, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
            .addComponent(ApproveText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        ApprovePanelLayout.setVerticalGroup(
            ApprovePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ApprovePanelLayout.createSequentialGroup()
                .addComponent(ApproveIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ApproveText, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanel.add(ApprovePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 400, 80, 80));

        titleLabel.setFont(new java.awt.Font("Tahoma", 1, 18));
        titleLabel.setText("Sold Motorcycles – What Kind of Motor Is Sold");
        mainPanel.add(titleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 15, 450, 30));

        searchField.setBackground(BODYCOLOR);
        searchField.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        searchField.setText("Search by motor name");
        mainPanel.add(searchField, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 15, 250, 28));

        jTable.setModel(new DefaultTableModel(new Object[][]{}, COLUMNS));
        jScrollPane1.setViewportView(jTable);
        mainPanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 50, 940, 370));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 1060, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
        );
        pack();
    }

    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel EditPanel;
    private javax.swing.JLabel EditIcon;
    private javax.swing.JLabel EditText;
    private javax.swing.JPanel SellPanel;
    private javax.swing.JLabel SellIcon;
    private javax.swing.JLabel SellText;
    private javax.swing.JPanel AddPanel;
    private javax.swing.JLabel AddIcon;
    private javax.swing.JLabel AddText;
    private javax.swing.JPanel RemovePanel;
    private javax.swing.JLabel RemoveIcon;
    private javax.swing.JLabel RemoveText;
    private javax.swing.JPanel ApprovePanel;
    private javax.swing.JLabel ApproveIcon;
    private javax.swing.JLabel ApproveText;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JTextField searchField;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable;
}
