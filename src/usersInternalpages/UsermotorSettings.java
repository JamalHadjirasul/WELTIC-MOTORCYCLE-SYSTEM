package usersInternalpages;

import Configuration.ConnectionConfig;
import Configuration.PasswordUtil;
import Configuration.SessionManager;
import Main.LoginPage;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ScrollPaneConstants;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;

public class UsermotorSettings extends InternalPageFrame {

    /** Load image resource; tries class loader and context class loader to avoid NPE when run as internal frame. */
    private static java.net.URL resource(String path) {
        if (path == null) return null;
        String p = path.startsWith("/") ? path.substring(1) : path;
        java.net.URL u = UsermotorSettings.class.getResource("/" + p);
        if (u != null) return u;
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        return cl != null ? cl.getResource(p) : null;
    }

    /** Null-safe ImageIcon loader. Returns null if resource not found. */
    private static javax.swing.ImageIcon loadIcon(String path) {
        java.net.URL url = resource(path);
        return url != null ? new javax.swing.ImageIcon(url) : null;
    }

    /** Null-safe JLabel icon setter (avoids ImageIcon NPE). */
    private static void setIconIfPresent(javax.swing.JLabel label, String path) {
        if (label == null) return;
        javax.swing.ImageIcon icon = loadIcon(path);
        if (icon != null) {
            label.setIcon(icon);
        }
    }

    private final DefaultTableModel tableModel;
    private final List<Integer> userIds = new ArrayList<>();
    private static final String[] USER_COLUMNS = {"ID", "Username", "Email", "Name"};
    private final int currentUserId;
    private javax.swing.JTable jTableBookings;
    private javax.swing.JPanel LogoutPanel;

    public UsermotorSettings(int currentUserId) {
        this.currentUserId = currentUserId;
        initComponents();
        tableModel = new DefaultTableModel(USER_COLUMNS, 0);
        // Keep the table model for profile loading/editing, but don't show a hidden/unused table in the UI.
        jTableBookings = null;
        // Ensure the designed lower area renders consistently (NetBeans preview color)
        jDesktopPane1.setOpaque(true);
        jDesktopPane1.setBackground(new Color(153, 153, 255));
        setupLogoutPanel();
        setupPanelListeners();
        refreshBuyMotorcyclePanel();
        addInternalFrameListener(new javax.swing.event.InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(javax.swing.event.InternalFrameEvent e) {
                refreshBuyMotorcyclePanel();
            }
        });
        loadCurrentUser();
    }

    /** Catalog cards sized to fit ~3 per row in the buy area without horizontal scroll. */
    private static final int CATALOG_IMG_W = 156;
    private static final int CATALOG_IMG_H = 98;
    private static final Dimension CATALOG_CARD_SIZE = new Dimension(188, 248);
    private static final Color CATALOG_BG = new Color(245, 245, 245);
    private static final Color CATALOG_IMG_PLACEHOLDER = new Color(248, 248, 248);

    private void refreshBuyMotorcyclePanel() {
        CatalogScrollablePanel buyPanel = new CatalogScrollablePanel(14, 14);
        buyPanel.setBackground(CATALOG_BG);
        buyPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 20, 12));

        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, name, quantity, image_path, specs, category, price_label FROM motor_inventory WHERE quantity > 0 ORDER BY name");
                 ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    int id = rs.getInt("id");
                    buyPanel.add(buildMotorCatalogCard(
                            id,
                            nullToEmpty(rs.getString("category")),
                            nullToEmpty(rs.getString("name")),
                            nullToEmpty(rs.getString("price_label")),
                            rs.getInt("quantity"),
                            nullToEmpty(rs.getString("image_path")),
                            nullToEmpty(rs.getString("specs"))));
                }
                if (!any) {
                    JLabel empty = new JLabel("<html><div style='text-align:center'>No motors in stock.<br><small>Check back soon.</small></div></html>",
                            javax.swing.SwingConstants.CENTER);
                    buyPanel.add(empty);
                }
            }
        } catch (SQLException e) {
            buyPanel.add(new JLabel("Could not load inventory: " + e.getMessage()));
        } finally {
            ConnectionConfig.close(conn);
        }

        jScrollPane2.setViewportView(buyPanel);
        jScrollPane2.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        jScrollPane2.getVerticalScrollBar().setUnitIncrement(28);
        jScrollPane2.setBackground(CATALOG_BG);
        jScrollPane2.getViewport().setBackground(CATALOG_BG);
    }

    private JPanel buildMotorCatalogCard(int invId, String category, String name, String priceLabel,
            int quantity, String imagePath, String specs) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setPreferredSize(CATALOG_CARD_SIZE);
        card.setMaximumSize(CATALOG_CARD_SIZE);
        card.setMinimumSize(CATALOG_CARD_SIZE);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(14, 14, 12, 14)));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        String catShow = category.isEmpty() ? "Motorcycle" : category;
        JLabel catLab = new JLabel(catShow);
        catLab.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        catLab.setForeground(new Color(110, 110, 110));
        catLab.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLab = new JLabel("<html><div style='width:152px'>" + escapeForHtml(name) + "</div></html>");
        nameLab.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        nameLab.setAlignmentX(Component.LEFT_ALIGNMENT);

        String priceShow = priceLabel.isEmpty() ? " " : priceLabel;
        JLabel priceLab = new JLabel("<html><div style='width:152px'>" + escapeForHtml(priceShow) + "</div></html>");
        priceLab.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        priceLab.setForeground(new Color(40, 40, 40));
        priceLab.setAlignmentX(Component.LEFT_ALIGNMENT);

        textCol.add(catLab);
        textCol.add(Box.createVerticalStrut(6));
        textCol.add(nameLab);
        textCol.add(Box.createVerticalStrut(8));
        textCol.add(priceLab);

        JPanel imgWrap = new JPanel(new BorderLayout());
        imgWrap.setOpaque(true);
        imgWrap.setBackground(CATALOG_IMG_PLACEHOLDER);
        imgWrap.setBorder(BorderFactory.createLineBorder(new Color(235, 235, 235), 1));
        JLabel imgLabel = new JLabel("", javax.swing.SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(CATALOG_IMG_W, CATALOG_IMG_H));
        javax.swing.ImageIcon icon = resolveMotorImageIcon(imagePath);
        if (icon != null) {
            imgLabel.setIcon(scaleIcon(icon, CATALOG_IMG_W, CATALOG_IMG_H));
        } else {
            setIconIfPresent(imgLabel, "/Images/icons8-motorcycle-64.png");
        }
        imgWrap.add(imgLabel, BorderLayout.CENTER);

        JLabel stockLab = new JLabel("In stock: " + quantity);
        stockLab.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        stockLab.setForeground(new Color(100, 100, 100));
        stockLab.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel southBits = new JPanel();
        southBits.setLayout(new BoxLayout(southBits, BoxLayout.Y_AXIS));
        southBits.setOpaque(false);
        southBits.add(stockLab);

        card.add(textCol, BorderLayout.NORTH);
        card.add(imgWrap, BorderLayout.CENTER);
        card.add(southBits, BorderLayout.SOUTH);

        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showMotorViewDialog(invId, category, name, priceLabel, quantity, imagePath, specs);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(250, 252, 255));
                imgWrap.setBackground(new Color(240, 245, 252));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                imgWrap.setBackground(CATALOG_IMG_PLACEHOLDER);
            }
        });
        return card;
    }

    private static String escapeForHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** View details: image, specs, buy. */
    private void showMotorViewDialog(int invId, String category, String name, String priceLabel,
            int quantity, String imagePath, String specs) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "View – " + name, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        root.setBackground(CATALOG_BG);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        JLabel img = new JLabel("", javax.swing.SwingConstants.CENTER);
        javax.swing.ImageIcon ic = resolveMotorImageIcon(imagePath);
        if (ic != null) {
            img.setIcon(scaleIcon(ic, 320, 220));
        } else {
            setIconIfPresent(img, "/Images/icons8-motorcycle-64.png");
        }
        top.add(img);
        top.add(Box.createVerticalStrut(10));
        if (category != null && !category.isEmpty()) {
            JLabel cat = new JLabel(category);
            cat.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            cat.setForeground(new Color(110, 110, 110));
            cat.setAlignmentX(Component.CENTER_ALIGNMENT);
            top.add(cat);
            top.add(Box.createVerticalStrut(4));
        }
        JLabel title = new JLabel(name);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(title);
        if (priceLabel != null && !priceLabel.isEmpty()) {
            top.add(Box.createVerticalStrut(6));
            JLabel price = new JLabel(priceLabel);
            price.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            price.setAlignmentX(Component.CENTER_ALIGNMENT);
            top.add(price);
        }
        JLabel stock = new JLabel("In stock: " + quantity);
        stock.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(Box.createVerticalStrut(8));
        top.add(stock);

        JTextArea ta = new JTextArea(specs != null && !specs.isEmpty()
                ? specs
                : "No specifications listed for this motor.");
        ta.setEditable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(ta);
        scroll.setPreferredSize(new Dimension(360, 160));

        JPanel mid = new JPanel(new BorderLayout(6, 6));
        mid.setOpaque(false);
        JLabel specLabel = new JLabel("Specifications:");
        specLabel.setFont(specLabel.getFont().deriveFont(Font.BOLD));
        mid.add(specLabel, BorderLayout.NORTH);
        mid.add(scroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        center.add(mid, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton buyBtn = new JButton("Buy this motor");
        JButton closeBtn = new JButton("Close");
        buyBtn.addActionListener(e -> {
            dlg.dispose();
            performBuyMotorcycle(invId);
        });
        closeBtn.addActionListener(e -> dlg.dispose());
        actions.add(buyBtn);
        actions.add(closeBtn);

        root.add(center, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    /** Classpath path (e.g. /Images/bike.png) or absolute file path to an image file. */
    private javax.swing.ImageIcon resolveMotorImageIcon(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }
        String p = imagePath.trim();
        if (p.startsWith("/")) {
            java.net.URL u = resource(p);
            if (u != null) {
                return new javax.swing.ImageIcon(u);
            }
            return null;
        }
        java.io.File f = new java.io.File(p);
        if (f.isFile()) {
            return new javax.swing.ImageIcon(f.getAbsolutePath());
        }
        return null;
    }

    private static javax.swing.ImageIcon scaleIcon(javax.swing.ImageIcon src, int maxW, int maxH) {
        if (src == null) {
            return null;
        }
        int w = src.getIconWidth();
        int h = src.getIconHeight();
        if (w <= 0 || h <= 0) {
            return src;
        }
        double scale = Math.min((double) maxW / w, (double) maxH / h);
        int nw = Math.max(1, (int) Math.round(w * scale));
        int nh = Math.max(1, (int) Math.round(h * scale));
        Image img = src.getImage().getScaledInstance(nw, nh, Image.SCALE_SMOOTH);
        return new javax.swing.ImageIcon(img);
    }

    /** Payment type: Cash or Monthly Payment */
    private static final String[] PAYMENT_TYPES = {"Cash", "Monthly Payment"};
    /** How user pays: Bank, GCash, or Monthly Installment */
    private static final String[] PAYMENT_CHANNELS = {"Bank", "GCash", "Monthly Installment"};

    /** Parses comma-separated color options from admin inventory; default list if empty. */
    private static String[] parseColorChoices(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return new String[]{"Black", "White", "Silver", "Red", "Blue", "Matte Gray"};
        }
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String p : raw.split(",")) {
            String t = p.trim();
            if (!t.isEmpty()) {
                out.add(t);
            }
        }
        return out.isEmpty() ? new String[]{"Black", "White", "Silver"} : out.toArray(new String[0]);
    }

    /** Show buy form; pass inventory id when opened from a motor's view dialog, or null to pick from list. */
    private void performBuyMotorcycle(Integer preselectedInventoryId) {
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();

            java.util.List<String> names = new java.util.ArrayList<>();
            java.util.List<Integer> ids = new java.util.ArrayList<>();
            Map<Integer, String> colorOptsByInvId = new HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, name, quantity, color_options FROM motor_inventory WHERE quantity > 0 ORDER BY name");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int mid = rs.getInt("id");
                    ids.add(mid);
                    names.add(rs.getString("name") + " (" + rs.getInt("quantity") + " left)");
                    colorOptsByInvId.put(mid, rs.getString("color_options"));
                }
            }
            if (names.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No motors available in the Motorcycle Shop inventory.", "Motorcycle Shop", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JTextField quantityField = new JTextField(20);
            quantityField.setText("1");
            JTextField dateField = new JTextField(20);
            dateField.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
            JComboBox<String> paymentTypeCombo = new JComboBox<>(PAYMENT_TYPES);
            JComboBox<String> paymentChannelCombo = new JComboBox<>(PAYMENT_CHANNELS);
            final JComboBox<String> colorCombo = new JComboBox<>();

            java.util.function.Consumer<Integer> fillColorCombo = invId -> {
                colorCombo.removeAllItems();
                for (String c : parseColorChoices(colorOptsByInvId.get(invId))) {
                    colorCombo.addItem(c);
                }
            };

            JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
            javax.swing.JComboBox<String> motorCombo = null;
            if (preselectedInventoryId != null) {
                int idxPick = ids.indexOf(preselectedInventoryId);
                if (idxPick < 0) {
                    JOptionPane.showMessageDialog(this, "This motor is no longer available.", "Motorcycle Shop", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String displayOnly = names.get(idxPick).replaceAll(" \\(\\d+ left\\)$", "").trim();
                JLabel motorLab = new JLabel(displayOnly);
                motorLab.setFont(motorLab.getFont().deriveFont(Font.BOLD));
                panel.add(new javax.swing.JLabel("Motor:"));
                panel.add(motorLab);
                fillColorCombo.accept(preselectedInventoryId);
            } else {
                motorCombo = new javax.swing.JComboBox<>(names.toArray(new String[0]));
                motorCombo.setPreferredSize(new java.awt.Dimension(280, 25));
                panel.add(new javax.swing.JLabel("Motor (from Motorcycle Shop):"));
                JPanel comboPanel = new JPanel();
                comboPanel.add(motorCombo);
                panel.add(comboPanel);
                fillColorCombo.accept(ids.get(motorCombo.getSelectedIndex()));
                final javax.swing.JComboBox<String> motorComboFinal = motorCombo;
                motorCombo.addItemListener(e -> {
                    if (e.getStateChange() == ItemEvent.SELECTED) {
                        int i = motorComboFinal.getSelectedIndex();
                        if (i >= 0 && i < ids.size()) {
                            fillColorCombo.accept(ids.get(i));
                        }
                    }
                });
            }
            panel.add(new javax.swing.JLabel("Color:"));
            panel.add(colorCombo);
            panel.add(new javax.swing.JLabel("Quantity:"));
            panel.add(quantityField);
            panel.add(new javax.swing.JLabel("Payment type (Cash or Monthly):"));
            panel.add(paymentTypeCombo);
            panel.add(new javax.swing.JLabel("Pay via (Bank / GCash / Installment):"));
            panel.add(paymentChannelCombo);
            panel.add(new javax.swing.JLabel("Date:"));
            panel.add(dateField);

            if (JOptionPane.showConfirmDialog(this, panel, "Motorcycle Selling – Receipt", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }

            int idx;
            if (preselectedInventoryId != null) {
                idx = ids.indexOf(preselectedInventoryId);
            } else {
                idx = motorCombo.getSelectedIndex();
            }
            if (idx < 0 || idx >= ids.size()) {
                return;
            }
            int invId = ids.get(idx);
            String displayName = names.get(idx);
            String motorName = displayName.replaceAll(" \\(\\d+ left\\)$", "").trim();

            int toSell;
            try {
                toSell = Integer.parseInt(quantityField.getText().trim());
                if (toSell <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be at least 1.", "Motorcycle Selling", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter a valid quantity.", "Motorcycle Selling", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Confirm quantity against current inventory
            Integer currentQty = null;
            try (PreparedStatement ps = conn.prepareStatement("SELECT quantity FROM motor_inventory WHERE id = ?")) {
                ps.setInt(1, invId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        currentQty = rs.getInt("quantity");
                    }
                }
            }
            if (currentQty == null || toSell > currentQty) {
                JOptionPane.showMessageDialog(this, "Not enough quantity in inventory.", "Motorcycle Selling", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String paymentType = String.valueOf(paymentTypeCombo.getSelectedItem()).trim();
            if (paymentType.isEmpty()) paymentType = "Cash";
            String paymentChannel = String.valueOf(paymentChannelCombo.getSelectedItem()).trim();
            if (paymentChannel.isEmpty()) paymentChannel = "Bank";
            String paymentMethod = paymentType + " - " + paymentChannel;
            String date = dateField.getText().trim();
            if (date.isEmpty()) {
                date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
            }
            String passengerName = tableModel.getRowCount() > 0 ? String.valueOf(tableModel.getValueAt(0, 3)) : "User";
            String motorColor = String.valueOf(colorCombo.getSelectedItem()).trim();
            if (motorColor.isEmpty()) {
                motorColor = "—";
            }

            conn.setAutoCommit(false);
            // 1) Decrease inventory
            try (PreparedStatement up = conn.prepareStatement("UPDATE motor_inventory SET quantity = quantity - ? WHERE id = ?")) {
                up.setInt(1, toSell);
                up.setInt(2, invId);
                up.executeUpdate();
            }
            // 2) Record in motor_sold so admin SOLD page sees it (Pending until admin approves)
            try (PreparedStatement insSold = conn.prepareStatement(
                    "INSERT INTO motor_sold (motor_name, quantity, approval_status, passenger_id, payment_type, payment_channel) VALUES (?, ?, 'Pending', ?, ?, ?)")) {
                insSold.setString(1, motorName);
                insSold.setInt(2, toSell);
                insSold.setInt(3, currentUserId);
                insSold.setString(4, paymentType);
                insSold.setString(5, paymentChannel);
                insSold.executeUpdate();
            }
            // 3) Record in bookings for this user (for receipts / history)
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO bookings (passenger, passenger_id, route, seat, date, status, v_type, payment_method, motor_color) "
                  + "VALUES (?, ?, ?, ?, ?, 'Confirmed', ?, ?, ?)")) {
                ps.setString(1, passengerName);
                ps.setInt(2, currentUserId);
                ps.setString(3, motorName);
                ps.setString(4, String.valueOf(toSell));
                ps.setString(5, date);
                ps.setString(6, "Motorcycle");
                ps.setString(7, paymentMethod);
                ps.setString(8, motorColor);
                ps.executeUpdate();
            }

            conn.commit();
            int view = JOptionPane.showConfirmDialog(this,
                    "Purchase complete! View receipts?",
                    "Done",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);
            if (view == JOptionPane.YES_OPTION) {
                performViewReceipts();
            }
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) { }
            JOptionPane.showMessageDialog(this, "Failed to save purchase: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) { }
            ConnectionConfig.close(conn);
        }
    }

    private void loadCurrentUser() {
        loadUsersFromDb(currentUserId);
    }

    private void loadUsersFromDb(Integer filterById) {
        tableModel.setRowCount(0);
        userIds.clear();
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            int id = filterById != null ? filterById : currentUserId;
            String sql = "SELECT u_id, username, email, name FROM users WHERE u_id = ? ORDER BY u_id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        userIds.add(rs.getInt("u_id"));
                        tableModel.addRow(new Object[]{
                            rs.getInt("u_id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("name")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load profile: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
        updateUserInfoPanel();
    }

    private void updateUserInfoPanel() {
        if (tableModel == null || tableModel.getRowCount() == 0) {
            return;
        }
        int row = 0;
        Object id = tableModel.getValueAt(row, 0);
        Object username = tableModel.getValueAt(row, 1);
        Object email = tableModel.getValueAt(row, 2);
        Object name = tableModel.getValueAt(row, 3);
    
        UserID.setText("User ID: " + String.valueOf(id));
        UserName.setText("Username: " + String.valueOf(username));
        Name.setText("Name: " + String.valueOf(name));
        Email.setText("Email: " + String.valueOf(email));
    }

    private void setupPanelListeners() {
        Cursor handCursor = new Cursor(Cursor.HAND_CURSOR);

        EditPasswordPanel.setCursor(handCursor);
        EditPasswordPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performChangePassword();
            }
        });

        BookingHistoryPanel.setCursor(handCursor);
        BookingHistoryPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openMotorcycleTransactions();
            }
        });

        ViewReceiptsPanel.setCursor(handCursor);
        ViewReceiptsPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performViewReceipts();
            }
        });

        if (LogoutPanel != null) {
            LogoutPanel.setCursor(handCursor);
            LogoutPanel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    performLogout();
                }
            });
        }
        if (jTableBookings != null) {
            jTableBookings.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getClickCount() == 2 && jTableBookings.getSelectedRow() >= 0) {
                        performEditProfile();
                    }
                }
            });
        }

        // Add Edit Profile panel programmatically
        setupEditProfilePanel(handCursor);
    }

    private javax.swing.JPanel EditProfilePanel;
    Color navcolor = new Color(153, 153, 255);
    Color bodycolor = new Color(204, 204, 255);

    private void setupLogoutPanel() {
        LogoutPanel = new javax.swing.JPanel();
        LogoutPanel.setBackground(new Color(102, 102, 102));
        javax.swing.JLabel logoutLabel = new javax.swing.JLabel("LOGOUT");
        logoutLabel.setFont(new java.awt.Font("Tahoma", 1, 11));
        logoutLabel.setForeground(java.awt.Color.WHITE);
        logoutLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(LogoutPanel);
        LogoutPanel.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(logoutLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(logoutLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        mainPanel.add(LogoutPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 60, 90, 30));
    }

    private void setupEditProfilePanel(Cursor handCursor) {
        EditProfilePanel = new javax.swing.JPanel();
        EditProfilePanel.setBackground(bodycolor);
        EditProfilePanel.setCursor(handCursor);
        
        javax.swing.JLabel editText = new javax.swing.JLabel("EDIT PROFILE");
        editText.setFont(new java.awt.Font("Tahoma", 1, 11));
        
        javax.swing.JLabel editIcon = new javax.swing.JLabel();
        editIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(editIcon, "/Images/icons8-edit-pencil-50.png");
        
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(EditProfilePanel);
        EditProfilePanel.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(editIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(editText)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(editIcon, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(editText, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        
        mainPanel.add(EditProfilePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, 180, 60));
        
        EditProfilePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performEditProfile();
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                EditProfilePanel.setBackground(navcolor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                EditProfilePanel.setBackground(bodycolor);
            }
        });
    }

    private void performLogout() {
        SessionManager.getInstance().logout();
        java.awt.Window top = SwingUtilities.getWindowAncestor(this);
        if (top != null) {
            top.dispose();
        }
        LoginPage loginPage = new LoginPage();
        loginPage.setLocationRelativeTo(null);
        loginPage.setVisible(true);
    }

    /** Shows motorcycle transactions: user's motor/booking transactions (what they transacted). */
    private void openMotorcycleTransactions() {
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            javax.swing.table.DefaultTableModel tm = new javax.swing.table.DefaultTableModel(
                    new String[]{"Transaction ID", "Motor / Item", "Quantity", "Payment", "Date", "Status"}, 0);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT b_id, COALESCE(v_type, route) AS motor, seat, COALESCE(payment_method,'') AS payment_method, date, COALESCE(status, 'Pending') AS status FROM bookings WHERE passenger_id = ? ORDER BY b_id DESC")) {
                ps.setInt(1, currentUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tm.addRow(new Object[]{
                                rs.getInt("b_id"),
                                nullToEmpty(rs.getString("motor")),
                                nullToEmpty(rs.getString("seat")),
                                nullToEmpty(rs.getString("payment_method")),
                                nullToEmpty(rs.getString("date")),
                                nullToEmpty(rs.getString("status"))
                        });
                    }
                }
            }
            javax.swing.JTable table = new javax.swing.JTable(tm);
            table.setEnabled(false);
            javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(table);
            scroll.setPreferredSize(new java.awt.Dimension(520, 300));
            JOptionPane.showMessageDialog(this, scroll, "Motorcycle Shop – My Sales", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load transactions: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    /** Shows motorcycle shop receipts; double-click or View opens a printable receipt slip. */
    private void performViewReceipts() {
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            final Connection dbConn = conn;
            javax.swing.table.DefaultTableModel tm = new javax.swing.table.DefaultTableModel(
                    new String[]{"Receipt #", "Motor", "Qty", "Payment", "Date", "Status"}, 0);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT b_id, b.passenger, b.route, b.v_type, b.seat, COALESCE(b.payment_method,'') AS payment_method, "
                  + "b.date, COALESCE(b.status,'') AS status FROM bookings b WHERE b.passenger_id = ? ORDER BY b.b_id DESC")) {
                ps.setInt(1, currentUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int bid = rs.getInt("b_id");
                        tm.addRow(new Object[]{
                                bid,
                                nullToEmpty(rs.getString("route")),
                                nullToEmpty(rs.getString("seat")),
                                nullToEmpty(rs.getString("payment_method")),
                                nullToEmpty(rs.getString("date")),
                                nullToEmpty(rs.getString("status"))
                        });
                    }
                }
            }
            if (tm.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No receipts yet.", "Motorcycle Shop – My Receipts", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            javax.swing.JTable table = new javax.swing.JTable(tm);
            table.setRowSelectionAllowed(true);
            table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
            if (table.getColumnModel().getColumnCount() > 0) {
                table.getColumnModel().getColumn(0).setPreferredWidth(72);
            }
            javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(table);
            scroll.setPreferredSize(new java.awt.Dimension(560, 280));

            JPanel south = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
            JButton viewBtn = new JButton("View receipt");
            JButton closeListBtn = new JButton("Close");
            south.add(viewBtn);
            south.add(closeListBtn);

            JPanel wrap = new JPanel(new java.awt.BorderLayout(8, 8));
            wrap.add(scroll, java.awt.BorderLayout.CENTER);
            wrap.add(south, java.awt.BorderLayout.SOUTH);

            Window owner = SwingUtilities.getWindowAncestor(this);
            JDialog listDialog = new JDialog(owner, "Motorcycle Shop – My Receipts", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
            listDialog.setContentPane(wrap);
            listDialog.pack();
            listDialog.setLocationRelativeTo(this);

            Runnable openSelected = () -> {
                int r = table.getSelectedRow();
                if (r < 0) {
                    JOptionPane.showMessageDialog(listDialog, "Select a receipt first.", "Receipts", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int bid = (Integer) tm.getValueAt(r, 0);
                openReceiptDetail(listDialog, dbConn, bid);
            };

            viewBtn.addActionListener(e -> openSelected.run());
            closeListBtn.addActionListener(e -> listDialog.dispose());
            table.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                        openSelected.run();
                    }
                }
            });

            listDialog.setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load receipts: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void openReceiptDetail(JDialog listDialog, Connection conn, int bookingId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT b_id, passenger, route, COALESCE(v_type,'') AS v_type, seat, "
              + "COALESCE(payment_method,'') AS payment_method, date, COALESCE(status,'') AS status, "
              + "COALESCE(motor_color,'') AS motor_color "
              + "FROM bookings WHERE b_id = ? AND passenger_id = ?")) {
            ps.setInt(1, bookingId);
            ps.setInt(2, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(listDialog, "Receipt not found.", "Receipt", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ReceiptDialog.ReceiptData d = new ReceiptDialog.ReceiptData();
                d.transactionId = rs.getInt("b_id");
                d.customer = nullToEmpty(rs.getString("passenger"));
                d.motor = nullToEmpty(rs.getString("route"));
                d.color = nullToEmpty(rs.getString("motor_color"));
                d.vehicleType = nullToEmpty(rs.getString("v_type"));
                if (d.vehicleType.isEmpty()) {
                    d.vehicleType = "Motorcycle";
                }
                d.quantity = nullToEmpty(rs.getString("seat"));
                d.transactionDate = formatReceiptDateTime(nullToEmpty(rs.getString("date")));
                d.paymentMethod = nullToEmpty(rs.getString("payment_method"));
                d.status = nullToEmpty(rs.getString("status"));
                if (d.status.isEmpty()) {
                    d.status = "Confirmed";
                }
                d.amountPaid = "—";

                Window owner = listDialog != null ? listDialog : SwingUtilities.getWindowAncestor(this);
                new ReceiptDialog(owner, d).setVisible(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(listDialog, "Failed to load receipt: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String formatReceiptDateTime(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String t = raw.trim();
        java.text.SimpleDateFormat out = new java.text.SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.ENGLISH);
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd"};
        for (String p : patterns) {
            try {
                java.text.SimpleDateFormat in = new java.text.SimpleDateFormat(p, Locale.ENGLISH);
                in.setLenient(true);
                return out.format(in.parse(t));
            } catch (java.text.ParseException ignored) {
                // try next
            }
        }
        return raw;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private void performEditProfile() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Profile not loaded.", "Settings", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = 0;
        JTextField usernameField = new JTextField(String.valueOf(tableModel.getValueAt(row, 1)), 20);
        JTextField emailField = new JTextField(String.valueOf(tableModel.getValueAt(row, 2)), 20);
        JTextField nameField = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)), 20);
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new javax.swing.JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new javax.swing.JLabel("Email:"));
        panel.add(emailField);
        panel.add(new javax.swing.JLabel("Name:"));
        panel.add(nameField);
        if (JOptionPane.showConfirmDialog(this, panel, "Edit Profile", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String name = nameField.getText().trim();
        if (username.isEmpty() || email.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username, email and name are required.", "Edit Profile", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement check = conn.prepareStatement("SELECT u_id FROM users WHERE username = ? AND u_id != ?")) {
                check.setString(1, username);
                check.setInt(2, currentUserId);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Username already in use. Choose another.", "Edit Profile", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement checkEmail = conn.prepareStatement("SELECT u_id FROM users WHERE email = ? AND u_id != ?")) {
                checkEmail.setString(1, email);
                checkEmail.setInt(2, currentUserId);
                try (ResultSet rs = checkEmail.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Email already registered. Choose another.", "Edit Profile", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET username = ?, email = ?, name = ? WHERE u_id = ?")) {
                ps.setString(1, username);
                ps.setString(2, email);
                ps.setString(3, name);
                ps.setInt(4, currentUserId);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Profile updated successfully.", "Edit Profile", JOptionPane.INFORMATION_MESSAGE);
            loadCurrentUser();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to update profile: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void performChangePassword() {
        JTextField currentPasswordField = new JTextField(20);
        JTextField newPasswordField = new JTextField(20);
        JTextField confirmField = new JTextField(20);
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new javax.swing.JLabel("Current password:"));
        panel.add(currentPasswordField);
        panel.add(new javax.swing.JLabel("New password:"));
        panel.add(newPasswordField);
        panel.add(new javax.swing.JLabel("Confirm new password:"));
        panel.add(confirmField);
        if (JOptionPane.showConfirmDialog(this, panel, "Change Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText().trim();
        String confirm = confirmField.getText();
        if (newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "New password cannot be empty.", "Change Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPassword.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "New password and confirmation do not match.", "Change Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("SELECT password FROM users WHERE u_id = ?")) {
                ps.setInt(1, currentUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !PasswordUtil.verifyPassword(currentPassword, rs.getString("password"))) {
                        JOptionPane.showMessageDialog(this, "Current password is incorrect.", "Change Password", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET password = ? WHERE u_id = ?")) {
                ps.setString(1, PasswordUtil.hashPassword(newPassword));
                ps.setInt(2, currentUserId);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Password changed successfully.", "Change Password", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to change password: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void performAddUser() {
        JTextField usernameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField passwordField = new JTextField(20);
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new javax.swing.JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new javax.swing.JLabel("Email:"));
        panel.add(emailField);
        panel.add(new javax.swing.JLabel("Name:"));
        panel.add(nameField);
        panel.add(new javax.swing.JLabel("Password:"));
        panel.add(passwordField);
        if (JOptionPane.showConfirmDialog(this, panel, "Add User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String name = nameField.getText().trim();
        String password = passwordField.getText().trim();
        if (username.isEmpty() || email.isEmpty() || name.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Add User", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement check = conn.prepareStatement("SELECT u_id FROM users WHERE username = ?")) {
                check.setString(1, username);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Username already exists.", "Add User", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement checkEmail = conn.prepareStatement("SELECT u_id FROM users WHERE email = ?")) {
                checkEmail.setString(1, email);
                try (ResultSet rs = checkEmail.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Email already registered.", "Add User", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, email, name, password) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, username);
                ps.setString(2, email);
                ps.setString(3, name);
                ps.setString(4, PasswordUtil.hashPassword(password));
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "User added successfully.", "Add User", JOptionPane.INFORMATION_MESSAGE);
            loadUsersFromDb(null);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to add user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void performEditUser() {
        int row = jTableBookings.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a user to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField usernameField = new JTextField(String.valueOf(tableModel.getValueAt(row, 1)), 20);
        JTextField emailField = new JTextField(String.valueOf(tableModel.getValueAt(row, 2)), 20);
        JTextField nameField = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)), 20);
        JTextField passwordField = new JTextField("", 20);
        passwordField.setToolTipText("Leave blank to keep current password");
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new javax.swing.JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new javax.swing.JLabel("Email:"));
        panel.add(emailField);
        panel.add(new javax.swing.JLabel("Name:"));
        panel.add(nameField);
        panel.add(new javax.swing.JLabel("New password (optional):"));
        panel.add(passwordField);
        if (JOptionPane.showConfirmDialog(this, panel, "Edit User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String name = nameField.getText().trim();
        String newPassword = passwordField.getText().trim();
        if (username.isEmpty() || email.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username, email and name are required.", "Edit User", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement check = conn.prepareStatement("SELECT u_id FROM users WHERE username = ? AND u_id != ?")) {
                check.setString(1, username);
                check.setInt(2, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Username already exists. Choose another.", "Edit User", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement checkEmail = conn.prepareStatement("SELECT u_id FROM users WHERE email = ? AND u_id != ?")) {
                checkEmail.setString(1, email);
                checkEmail.setInt(2, id);
                try (ResultSet rs = checkEmail.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Email already registered. Choose another.", "Edit User", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            if (!newPassword.isEmpty()) {
                try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET username = ?, email = ?, name = ?, password = ? WHERE u_id = ?")) {
                    ps.setString(1, username);
                    ps.setString(2, email);
                    ps.setString(3, name);
                    ps.setString(4, PasswordUtil.hashPassword(newPassword));
                    ps.setInt(5, id);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET username = ?, email = ?, name = ? WHERE u_id = ?")) {
                    ps.setString(1, username);
                    ps.setString(2, email);
                    ps.setString(3, name);
                    ps.setInt(4, id);
                    ps.executeUpdate();
                }
            }
            loadUsersFromDb(null);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to update user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void performDeleteUser() {
        int row = jTableBookings.getSelectedRow();
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE u_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            loadUsersFromDb(null);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to delete user: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        mainPanel = new javax.swing.JPanel();
        EditPasswordPanel = new javax.swing.JPanel();
        EditUserIcon = new javax.swing.JLabel();
        EditUserText = new javax.swing.JLabel();
        BookingHistoryPanel = new javax.swing.JPanel();
        EditUserText1 = new javax.swing.JLabel();
        EditUserIcon2 = new javax.swing.JLabel();
        jDesktopPane1 = new javax.swing.JDesktopPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        ViewReceiptsPanel = new javax.swing.JPanel();
        EditUserIcon1 = new javax.swing.JLabel();
        EditUserText2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        UserPanel = new javax.swing.JPanel();
        UserPanel2 = new javax.swing.JPanel();
        UserIcon1 = new javax.swing.JLabel();
        UserName = new javax.swing.JLabel();
        Name = new javax.swing.JLabel();
        UserID = new javax.swing.JLabel();
        Email = new javax.swing.JLabel();
        Welcoming3 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        jScrollPane1.setViewportView(jTextPane1);

        setPreferredSize(new java.awt.Dimension(790, 415));

        mainPanel.setBackground(new java.awt.Color(153, 204, 255));
        mainPanel.setPreferredSize(new java.awt.Dimension(1060, 440));
        mainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        EditPasswordPanel.setBackground(new java.awt.Color(153, 204, 255));

        EditUserIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EditUserIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/icons8-edit-pencil-50.png"))); // NOI18N

        EditUserText.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        EditUserText.setText("EDIT PASSWORD");

        javax.swing.GroupLayout EditPasswordPanelLayout = new javax.swing.GroupLayout(EditPasswordPanel);
        EditPasswordPanel.setLayout(EditPasswordPanelLayout);
        EditPasswordPanelLayout.setHorizontalGroup(
            EditPasswordPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, EditPasswordPanelLayout.createSequentialGroup()
                .addComponent(EditUserIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(EditUserText)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        EditPasswordPanelLayout.setVerticalGroup(
            EditPasswordPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EditPasswordPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(EditPasswordPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(EditUserIcon, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(EditUserText, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        mainPanel.add(EditPasswordPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 110, 180, 60));

        BookingHistoryPanel.setBackground(new java.awt.Color(153, 204, 255));

        EditUserText1.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        EditUserText1.setText("MOTORCYCLE TRANSACTIONS");

        EditUserIcon2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EditUserIcon2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/icons8-history-50.png"))); // NOI18N

        javax.swing.GroupLayout BookingHistoryPanelLayout = new javax.swing.GroupLayout(BookingHistoryPanel);
        BookingHistoryPanel.setLayout(BookingHistoryPanelLayout);
        BookingHistoryPanelLayout.setHorizontalGroup(
            BookingHistoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, BookingHistoryPanelLayout.createSequentialGroup()
                .addComponent(EditUserIcon2, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(EditUserText1, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        BookingHistoryPanelLayout.setVerticalGroup(
            BookingHistoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BookingHistoryPanelLayout.createSequentialGroup()
                .addGroup(BookingHistoryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(EditUserText1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(EditUserIcon2, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        mainPanel.add(BookingHistoryPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 170, 250, 60));

        jDesktopPane1.setLayer(jScrollPane2, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout jDesktopPane1Layout = new javax.swing.GroupLayout(jDesktopPane1);
        jDesktopPane1.setLayout(jDesktopPane1Layout);
        jDesktopPane1Layout.setHorizontalGroup(
            jDesktopPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 830, Short.MAX_VALUE)
        );
        jDesktopPane1Layout.setVerticalGroup(
            jDesktopPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jDesktopPane1Layout.createSequentialGroup()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        mainPanel.add(jDesktopPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 230, 830, 200));

        ViewReceiptsPanel.setBackground(new java.awt.Color(153, 204, 255));

        EditUserIcon1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EditUserIcon1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/icons8-view-32.png"))); // NOI18N

        EditUserText2.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        EditUserText2.setText("VIEW RECEIPTS");

        javax.swing.GroupLayout ViewReceiptsPanelLayout = new javax.swing.GroupLayout(ViewReceiptsPanel);
        ViewReceiptsPanel.setLayout(ViewReceiptsPanelLayout);
        ViewReceiptsPanelLayout.setHorizontalGroup(
            ViewReceiptsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ViewReceiptsPanelLayout.createSequentialGroup()
                .addComponent(EditUserIcon1, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(EditUserText2, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE))
        );
        ViewReceiptsPanelLayout.setVerticalGroup(
            ViewReceiptsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ViewReceiptsPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(ViewReceiptsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(EditUserIcon1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(EditUserText2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        mainPanel.add(ViewReceiptsPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 350, 180, 60));

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/Logo with Blue and Grey Color Theme.png"))); // NOI18N
        jLabel1.setText("jLabel1");
        mainPanel.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 50, 140, 110));

        UserPanel.setBackground(new java.awt.Color(255, 153, 153));

        UserPanel2.setBackground(new java.awt.Color(102, 102, 255));

        UserIcon1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        UserIcon1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/icons8-profile-picture-48.png"))); // NOI18N

        javax.swing.GroupLayout UserPanel2Layout = new javax.swing.GroupLayout(UserPanel2);
        UserPanel2.setLayout(UserPanel2Layout);
        UserPanel2Layout.setHorizontalGroup(
            UserPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(UserIcon1, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
        );
        UserPanel2Layout.setVerticalGroup(
            UserPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(UserIcon1, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
        );

        UserName.setText("Username:");

        Name.setText("Name:");

        UserID.setText("User ID:");

        Email.setText("Email:");

        javax.swing.GroupLayout UserPanelLayout = new javax.swing.GroupLayout(UserPanel);
        UserPanel.setLayout(UserPanelLayout);
        UserPanelLayout.setHorizontalGroup(
            UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(UserPanelLayout.createSequentialGroup()
                .addComponent(UserPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(UserName)
                    .addComponent(Name)
                    .addComponent(UserID)
                    .addComponent(Email))
                .addGap(0, 208, Short.MAX_VALUE))
        );
        UserPanelLayout.setVerticalGroup(
            UserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(UserPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(UserPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(UserName)
                .addGap(18, 18, 18)
                .addComponent(Name)
                .addGap(18, 18, 18)
                .addComponent(UserID)
                .addGap(18, 18, 18)
                .addComponent(Email)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        mainPanel.add(UserPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 40, 510, 170));

        Welcoming3.setBackground(new java.awt.Color(255, 255, 255));
        Welcoming3.setFont(new java.awt.Font("Cambria", 1, 18)); // NOI18N
        Welcoming3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Welcoming3.setText("USER DASHBOARD");
        mainPanel.add(Welcoming3, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 10, 200, 40));

        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/Logo with Blue and Grey Color Theme (1).png"))); // NOI18N
        jLabel2.setText("jLabel2");
        mainPanel.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 220, 310));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel BookingHistoryPanel;
    private javax.swing.JPanel EditPasswordPanel;
    private javax.swing.JLabel EditUserIcon;
    private javax.swing.JLabel EditUserIcon1;
    private javax.swing.JLabel EditUserIcon2;
    private javax.swing.JLabel EditUserText;
    private javax.swing.JLabel EditUserText1;
    private javax.swing.JLabel EditUserText2;
    private javax.swing.JLabel Email;
    private javax.swing.JLabel Name;
    private javax.swing.JLabel UserID;
    private javax.swing.JLabel UserIcon1;
    private javax.swing.JLabel UserName;
    private javax.swing.JPanel UserPanel;
    private javax.swing.JPanel UserPanel2;
    private javax.swing.JPanel ViewReceiptsPanel;
    private javax.swing.JLabel Welcoming3;
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextPane jTextPane1;
    private javax.swing.JPanel mainPanel;
    // End of variables declaration//GEN-END:variables
}
