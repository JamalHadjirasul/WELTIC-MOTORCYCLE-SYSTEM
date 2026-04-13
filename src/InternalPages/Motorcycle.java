package InternalPages;

import Configuration.ConnectionConfig;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.JLabel;

public class Motorcycle extends InternalPageFrame {
    
    /** Null-safe icon setter to avoid ImageIcon NPE when a resource is missing. */
    private static void setIconIfPresent(JLabel label, String path) {
        if (label == null || path == null) return;
        java.net.URL url = Motorcycle.class.getResource(path);
        if (url != null) {
            label.setIcon(new javax.swing.ImageIcon(url));
        }
    }

    Color navcolor = new Color(153,153,255);
    Color bodycolor = new Color(204,204,255);
    Color staycolor = new Color(204,204,255);

    private final DefaultTableModel tableModel;
    private final List<Integer> inventoryIds = new ArrayList<>();
    private static final String[] INVENTORY_COLUMNS = {"ID", "Motor", "Category", "Price", "Pieces Left", "Image", "Specs", "Color choices"};

    public Motorcycle() {
        initComponents();
        tableModel = (DefaultTableModel) jTableBookings.getModel();
        tableModel.setColumnIdentifiers(INVENTORY_COLUMNS);
        setupPanelListeners();
        setupSearch();
        loadInventoryFromDb(null);
    }

    private void loadInventoryFromDb(String filterByName) {
        tableModel.setRowCount(0);
        inventoryIds.clear();
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            String sql = "SELECT id, name, category, price_label, quantity, image_path, specs, color_options FROM motor_inventory";
            if (filterByName != null && !filterByName.isEmpty()) {
                sql += " WHERE name LIKE ?";
            }
            sql += " ORDER BY name";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (filterByName != null && !filterByName.isEmpty()) {
                    ps.setString(1, "%" + filterByName.trim() + "%");
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        inventoryIds.add(rs.getInt("id"));
                        tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            nullToEmpty(rs.getString("category")),
                            nullToEmpty(rs.getString("price_label")),
                            rs.getInt("quantity"),
                            nullToEmpty(rs.getString("image_path")),
                            truncateSpecs(nullToEmpty(rs.getString("specs"))),
                            truncateSpecs(nullToEmpty(rs.getString("color_options")))
                        });
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load inventory: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void setupSearch() {
        Search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { performSearch(); }
            @Override
            public void removeUpdate(DocumentEvent e) { performSearch(); }
            @Override
            public void changedUpdate(DocumentEvent e) { performSearch(); }
        });
    }

    private void performSearch() {
        String text = Search.getText().trim();
        loadInventoryFromDb(text.isEmpty() ? null : text);
    }

    private void setupPanelListeners() {
        Cursor handCursor = new Cursor(Cursor.HAND_CURSOR);

        EditPanel.setCursor(handCursor);
        EditPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                editMotor();
            }
        });

        BookTransPanel.setCursor(handCursor);
        BookTransPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                sellMotor();
            }
        });

        AddTransportationPanel.setCursor(handCursor);
        AddTransportationPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                addMotor();
            }
        });

        RemoveTransportationPanel.setCursor(handCursor);
        RemoveTransportationPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performRemoveMotor();
            }
        });
    }

    private void performRemoveMotor() {
        int row = jTableBookings.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a motor to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Remove this motor from inventory?", "Confirm Remove", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM motor_inventory WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            loadInventoryFromDb(null);
            JOptionPane.showMessageDialog(this, "Motor removed from inventory.", "Remove", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to remove: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void addMotor() {
        JTextField nameField = new JTextField(30);
        JTextField categoryField = new JTextField(30);
        categoryField.setToolTipText("e.g. Touring, Cruiser, Sport");
        JTextField priceField = new JTextField(30);
        priceField.setToolTipText("e.g. Starting at ₱150,000");
        JTextField quantityField = new JTextField(10);
        quantityField.setText("0");
        JTextField imageField = new JTextField(30);
        imageField.setToolTipText("Side-view photo: classpath /Images/... or full path to JPG/PNG");
        JTextArea specsArea = new JTextArea(5, 32);
        specsArea.setLineWrap(true);
        specsArea.setWrapStyleWord(true);
        JPanel grid = new JPanel(new GridLayout(6, 2, 5, 5));
        grid.add(new javax.swing.JLabel("Motor name (e.g. YAMAHA NMAX 155cc):"));
        grid.add(nameField);
        grid.add(new javax.swing.JLabel("Category (e.g. Scooter, Touring):"));
        grid.add(categoryField);
        grid.add(new javax.swing.JLabel("Price line (e.g. Starting at ₱150,000):"));
        grid.add(priceField);
        grid.add(new javax.swing.JLabel("Quantity (pieces):"));
        grid.add(quantityField);
        grid.add(new javax.swing.JLabel("Image path (optional):"));
        grid.add(imageField);
        JTextField colorOptionsField = new JTextField(30);
        colorOptionsField.setToolTipText("Comma-separated colors buyers can choose, e.g. Black, Matte Red, White, Gold");
        grid.add(new javax.swing.JLabel("Color choices (comma-separated):"));
        grid.add(colorOptionsField);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(grid, BorderLayout.NORTH);
        JPanel specBlock = new JPanel(new BorderLayout(4, 4));
        specBlock.add(new javax.swing.JLabel("Specifications (optional, shown to buyers):"), BorderLayout.NORTH);
        specBlock.add(new JScrollPane(specsArea), BorderLayout.CENTER);
        panel.add(specBlock, BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, panel, "Add Motor to Inventory", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Motor name is required.", "Add Motor", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity < 0) quantity = 0;
        } catch (NumberFormatException e) {
            quantity = 0;
        }
        String imagePath = imageField.getText().trim();
        String specs = specsArea.getText().trim();
        String category = categoryField.getText().trim();
        String priceLabel = priceField.getText().trim();
        String colorOptions = colorOptionsField.getText().trim();
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO motor_inventory (name, quantity, image_path, specs, category, price_label, color_options) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, name);
                ps.setInt(2, quantity);
                ps.setString(3, imagePath.isEmpty() ? null : imagePath);
                ps.setString(4, specs.isEmpty() ? null : specs);
                ps.setString(5, category.isEmpty() ? null : category);
                ps.setString(6, priceLabel.isEmpty() ? null : priceLabel);
                ps.setString(7, colorOptions.isEmpty() ? null : colorOptions);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Motor added successfully.", "Add Motor", JOptionPane.INFORMATION_MESSAGE);
            loadInventoryFromDb(null);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to add: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void editMotor() {
        int row = jTableBookings.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a motor to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField nameField = new JTextField(String.valueOf(tableModel.getValueAt(row, 1)), 30);
        JTextField categoryField = new JTextField(String.valueOf(tableModel.getValueAt(row, 2)), 30);
        JTextField priceField = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)), 30);
        priceField.setToolTipText("e.g. Starting at ₱150,000");
        JTextField quantityField = new JTextField(String.valueOf(tableModel.getValueAt(row, 4)), 10);
        Object imgCell = tableModel.getValueAt(row, 5);
        JTextField imageField = new JTextField(imgCell != null ? String.valueOf(imgCell) : "", 30);
        imageField.setToolTipText("Classpath resource e.g. /Images/mymotor.png or full path to a JPG/PNG file on disk");
        JTextField colorOptionsField = new JTextField(fetchColorOptionsById((Integer) tableModel.getValueAt(row, 0)), 30);
        colorOptionsField.setToolTipText("Comma-separated colors, e.g. Black, Matte Red, White, Gold");
        JTextArea specsArea = new JTextArea(5, 32);
        specsArea.setLineWrap(true);
        specsArea.setWrapStyleWord(true);
        specsArea.setText(fetchSpecsById((Integer) tableModel.getValueAt(row, 0)));
        JPanel grid = new JPanel(new GridLayout(6, 2, 5, 5));
        grid.add(new javax.swing.JLabel("Motor name:"));
        grid.add(nameField);
        grid.add(new javax.swing.JLabel("Category (e.g. Scooter, Touring):"));
        grid.add(categoryField);
        grid.add(new javax.swing.JLabel("Price line (e.g. Starting at ₱150,000):"));
        grid.add(priceField);
        grid.add(new javax.swing.JLabel("Pieces left:"));
        grid.add(quantityField);
        grid.add(new javax.swing.JLabel("Image path (optional):"));
        grid.add(imageField);
        grid.add(new javax.swing.JLabel("Color choices (comma-separated):"));
        grid.add(colorOptionsField);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(grid, BorderLayout.NORTH);
        JPanel specBlock = new JPanel(new BorderLayout(4, 4));
        specBlock.add(new javax.swing.JLabel("Specifications (optional):"), BorderLayout.NORTH);
        specBlock.add(new JScrollPane(specsArea), BorderLayout.CENTER);
        panel.add(specBlock, BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, panel, "Edit Motor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Motor name is required.", "Edit Motor", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity < 0) quantity = 0;
        } catch (NumberFormatException e) {
            quantity = 0;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        String imagePath = imageField.getText().trim();
        String specs = specsArea.getText().trim();
        String category = categoryField.getText().trim();
        String priceLabel = priceField.getText().trim();
        String colorOptions = colorOptionsField.getText().trim();
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE motor_inventory SET name = ?, category = ?, price_label = ?, quantity = ?, image_path = ?, specs = ?, color_options = ? WHERE id = ?")) {
                ps.setString(1, name);
                ps.setString(2, category.isEmpty() ? null : category);
                ps.setString(3, priceLabel.isEmpty() ? null : priceLabel);
                ps.setInt(4, quantity);
                ps.setString(5, imagePath.isEmpty() ? null : imagePath);
                ps.setString(6, specs.isEmpty() ? null : specs);
                ps.setString(7, colorOptions.isEmpty() ? null : colorOptions);
                ps.setInt(8, id);
                ps.executeUpdate();
            }
            loadInventoryFromDb(null);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to update: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private String fetchSpecsById(int motorId) {
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("SELECT specs FROM motor_inventory WHERE id = ?")) {
                ps.setInt(1, motorId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return nullToEmpty(rs.getString("specs"));
                    }
                }
            }
        } catch (SQLException e) {
            return "";
        } finally {
            ConnectionConfig.close(conn);
        }
        return "";
    }

    private String fetchColorOptionsById(int motorId) {
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("SELECT color_options FROM motor_inventory WHERE id = ?")) {
                ps.setInt(1, motorId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return nullToEmpty(rs.getString("color_options"));
                    }
                }
            }
        } catch (SQLException e) {
            return "";
        } finally {
            ConnectionConfig.close(conn);
        }
        return "";
    }

    private void sellMotor() {
        int row = jTableBookings.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a motor to sell.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String motorName = String.valueOf(tableModel.getValueAt(row, 1));
        int piecesLeft = (Integer) tableModel.getValueAt(row, 4);
        if (piecesLeft <= 0) {
            JOptionPane.showMessageDialog(this, "No pieces left to sell for " + motorName, "Cannot Sell", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField quantityField = new JTextField(10);
        quantityField.setText("1");
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new javax.swing.JLabel("Motor:"));
        panel.add(new javax.swing.JLabel(motorName + " (" + piecesLeft + " pieces left)"));
        panel.add(new javax.swing.JLabel("Quantity to sell:"));
        panel.add(quantityField);
        if (JOptionPane.showConfirmDialog(this, panel, "Sell Motor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        int toSell;
        try {
            toSell = Integer.parseInt(quantityField.getText().trim());
            if (toSell <= 0 || toSell > piecesLeft) {
                JOptionPane.showMessageDialog(this, "Quantity must be between 1 and " + piecesLeft + ".", "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid number.", "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement update = conn.prepareStatement("UPDATE motor_inventory SET quantity = quantity - ? WHERE id = ?")) {
                update.setInt(1, toSell);
                update.setInt(2, id);
                update.executeUpdate();
            }
            try (PreparedStatement insert = conn.prepareStatement("INSERT INTO motor_sold (motor_name, quantity, approval_status) VALUES (?, ?, 'Approved')")) {
                insert.setString(1, motorName);
                insert.setInt(2, toSell);
                insert.executeUpdate();
            }
            conn.commit();
            JOptionPane.showMessageDialog(this, "Sold " + toSell + " x " + motorName + ".", "Sold", JOptionPane.INFORMATION_MESSAGE);
            loadInventoryFromDb(null);
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) { }
            JOptionPane.showMessageDialog(this, "Failed to record sale: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) { }
            ConnectionConfig.close(conn);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTableBookings = new javax.swing.JTable();
        EditPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        AddTransportationPanel = new javax.swing.JPanel();
        AddTransText = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        RemoveTransportationPanel = new javax.swing.JPanel();
        RemoveTransportationText = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        Search = new javax.swing.JTextField();
        BookTransPanel = new javax.swing.JPanel();
        BookTransText = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        SearchSep = new javax.swing.JSeparator();

        setPreferredSize(new java.awt.Dimension(1060, 440));

        mainPanel.setBackground(new java.awt.Color(153, 204, 255));
        mainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        javax.swing.GroupLayout jScrollPane1Layout = new javax.swing.GroupLayout(jScrollPane1.getViewport());
        jScrollPane1.getViewport().setLayout(jScrollPane1Layout);
        jScrollPane1Layout.setHorizontalGroup(
            jScrollPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTableBookings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jScrollPane1Layout.setVerticalGroup(
            jScrollPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTableBookings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        mainPanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 50, 940, 370));

        EditPanel.setBackground(new java.awt.Color(153, 204, 255));
        EditPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                EditPanelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                EditPanelMouseExited(evt);
            }
        });

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(jLabel1, "/Images/icons8-edit-property-48.png");

        jLabel2.setFont(new java.awt.Font("Bahnschrift", 1, 11)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("EDIT");

        javax.swing.GroupLayout EditPanelLayout = new javax.swing.GroupLayout(EditPanel);
        EditPanel.setLayout(EditPanelLayout);
        EditPanelLayout.setHorizontalGroup(
            EditPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        EditPanelLayout.setVerticalGroup(
            EditPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EditPanelLayout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        mainPanel.add(EditPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 80, 80));

        AddTransportationPanel.setBackground(new java.awt.Color(153, 204, 255));
        AddTransportationPanel.setPreferredSize(new java.awt.Dimension(80, 80));
        AddTransportationPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                AddTransportationPanelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                AddTransportationPanelMouseExited(evt);
            }
        });

        AddTransText.setFont(new java.awt.Font("Bahnschrift", 1, 11)); // NOI18N
        AddTransText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        AddTransText.setText("ADD");

        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(jLabel5, "/Images/icons8-add-properties-48.png");

        javax.swing.GroupLayout AddTransportationPanelLayout = new javax.swing.GroupLayout(AddTransportationPanel);
        AddTransportationPanel.setLayout(AddTransportationPanelLayout);
        AddTransportationPanelLayout.setHorizontalGroup(
            AddTransportationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(AddTransText, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
        );
        AddTransportationPanelLayout.setVerticalGroup(
            AddTransportationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AddTransportationPanelLayout.createSequentialGroup()
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AddTransText, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        mainPanel.add(AddTransportationPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, -1, -1));

        RemoveTransportationPanel.setBackground(new java.awt.Color(153, 204, 255));
        RemoveTransportationPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                RemoveTransportationPanelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                RemoveTransportationPanelMouseExited(evt);
            }
        });

        RemoveTransportationText.setFont(new java.awt.Font("Bahnschrift", 1, 11)); // NOI18N
        RemoveTransportationText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        RemoveTransportationText.setText("REMOVE");

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(jLabel3, "/Images/icons8-remove-48.png");

        javax.swing.GroupLayout RemoveTransportationPanelLayout = new javax.swing.GroupLayout(RemoveTransportationPanel);
        RemoveTransportationPanel.setLayout(RemoveTransportationPanelLayout);
        RemoveTransportationPanelLayout.setHorizontalGroup(
            RemoveTransportationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(RemoveTransportationText, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE)
            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        RemoveTransportationPanelLayout.setVerticalGroup(
            RemoveTransportationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, RemoveTransportationPanelLayout.createSequentialGroup()
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(RemoveTransportationText, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        mainPanel.add(RemoveTransportationPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 310, 80, 80));

        Search.setBackground(new java.awt.Color(153, 204, 255));
        Search.setForeground(new java.awt.Color(255, 255, 255));
        Search.setText("Search motor by name");
        Search.setBorder(null);
        Search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SearchActionPerformed(evt);
            }
        });
        mainPanel.add(Search, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 10, 660, 30));

        BookTransPanel.setBackground(new java.awt.Color(153, 204, 255));
        BookTransPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                BookTransPanelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                BookTransPanelMouseExited(evt);
            }
        });

        BookTransText.setBackground(new java.awt.Color(204, 204, 255));
        BookTransText.setFont(new java.awt.Font("Bahnschrift", 1, 11)); // NOI18N
        BookTransText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        BookTransText.setText("SELL");

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(jLabel4, "/Images/icons8-motorcycle-64.png");

        javax.swing.GroupLayout BookTransPanelLayout = new javax.swing.GroupLayout(BookTransPanel);
        BookTransPanel.setLayout(BookTransPanelLayout);
        BookTransPanelLayout.setHorizontalGroup(
            BookTransPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(BookTransPanelLayout.createSequentialGroup()
                .addComponent(BookTransText, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        BookTransPanelLayout.setVerticalGroup(
            BookTransPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, BookTransPanelLayout.createSequentialGroup()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BookTransText, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        mainPanel.add(BookTransPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 80, 90));
        mainPanel.add(SearchSep, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 40, 670, 10));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 1060, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 427, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void SearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchActionPerformed
        performSearchByID();
    }//GEN-LAST:event_SearchActionPerformed

    private void EditPanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_EditPanelMouseEntered
        EditPanel.setBackground(navcolor);
    }//GEN-LAST:event_EditPanelMouseEntered

    private void EditPanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_EditPanelMouseExited
        EditPanel.setBackground(bodycolor);
    }//GEN-LAST:event_EditPanelMouseExited

    private void AddTransportationPanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddTransportationPanelMouseEntered
        AddTransportationPanel.setBackground(navcolor);
    }//GEN-LAST:event_AddTransportationPanelMouseEntered

    private void AddTransportationPanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AddTransportationPanelMouseExited
        AddTransportationPanel.setBackground(bodycolor);
    }//GEN-LAST:event_AddTransportationPanelMouseExited

    private void RemoveTransportationPanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RemoveTransportationPanelMouseEntered
        RemoveTransportationPanel.setBackground(navcolor);
    }//GEN-LAST:event_RemoveTransportationPanelMouseEntered

    private void RemoveTransportationPanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_RemoveTransportationPanelMouseExited
        RemoveTransportationPanel.setBackground(bodycolor);
    }//GEN-LAST:event_RemoveTransportationPanelMouseExited

    private void BookTransPanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BookTransPanelMouseEntered
        BookTransPanel.setBackground(navcolor);
    }//GEN-LAST:event_BookTransPanelMouseEntered

    private void BookTransPanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BookTransPanelMouseExited
        BookTransPanel.setBackground(bodycolor);
    }//GEN-LAST:event_BookTransPanelMouseExited

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel AddTransText;
    private javax.swing.JPanel AddTransportationPanel;
    private javax.swing.JPanel BookTransPanel;
    private javax.swing.JLabel BookTransText;
    private javax.swing.JPanel EditPanel;
    private javax.swing.JPanel RemoveTransportationPanel;
    private javax.swing.JLabel RemoveTransportationText;
    private javax.swing.JTextField Search;
    private javax.swing.JSeparator SearchSep;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTableBookings;
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables

    private void performSearchByID() {
        performSearch();
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String truncateSpecs(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        String t = s.replace('\n', ' ').trim();
        return t.length() > 40 ? t.substring(0, 37) + "..." : t;
    }
}
