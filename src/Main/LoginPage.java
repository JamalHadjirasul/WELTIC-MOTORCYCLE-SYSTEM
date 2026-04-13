package Main;

import Configuration.ConnectionConfig;
import Configuration.PasswordUtil;
import Configuration.SessionManager;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JLabel;

public class LoginPage extends javax.swing.JFrame {
        
    Color navcolor = new Color(153,153,255);
    Color bodycolor = new Color(255,255,255);
    Color staycolor = new Color(153,153,255);

    /** Null-safe icon setter to avoid ImageIcon NPE when a resource is missing. */
    private static void setIconIfPresent(JLabel label, String path) {
        if (label == null || path == null) return;
        java.net.URL url = LoginPage.class.getResource(path);
        if (url != null) {
            label.setIcon(new javax.swing.ImageIcon(url));
        }
    }
    
    public LoginPage() {
        initComponents();
        setupPanelListeners();
    }

    private void setupPanelListeners() {
        Cursor handCursor = new Cursor(Cursor.HAND_CURSOR);

        LoginBtnPanel.setCursor(handCursor);
        LoginBtnPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performLogin();
            }
        });

        RegisterPanel.setCursor(handCursor);
        RegisterPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openRegisterFrame();
            }
        });
    }

    private void performLogin() {
        String username = UsernameField.getText().trim();
        String password = PasswordField.getText().trim();
        if (username.isEmpty() || password.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please enter username and password.",
                "Login",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            int userId = 0;
            String role = "user";
            String status = "Active";

            // Prefer role-based login; fallback if DB doesn't have `role` column yet.
            boolean loaded = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT u_id, password, COALESCE(role, 'user') AS role, COALESCE(status, 'Pending') AS status FROM users WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        javax.swing.JOptionPane.showMessageDialog(this,
                                "Invalid username or password.",
                                "Login Failed",
                                javax.swing.JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    userId = rs.getInt("u_id");
                    role = rs.getString("role");
                    if (role == null) role = "user";
                    status = rs.getString("status");
                    if (status == null) status = "Active"; // treat legacy users as active
                    String storedHash = rs.getString("password");
                    if (!PasswordUtil.verifyPassword(password, storedHash)) {
                        javax.swing.JOptionPane.showMessageDialog(this,
                                "Invalid username or password.",
                                "Login Failed",
                                javax.swing.JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    loaded = true;
                }
            } catch (SQLException roleQueryFailed) {
                String msg = roleQueryFailed.getMessage() != null ? roleQueryFailed.getMessage().toLowerCase() : "";
                // If the `role` column is missing, do a legacy login query.
                if (msg.contains("role") && (msg.contains("unknown") || msg.contains("column") || msg.contains("no such"))) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT u_id, password FROM users WHERE username = ?")) {
                        ps.setString(1, username);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                javax.swing.JOptionPane.showMessageDialog(this,
                                        "Invalid username or password.",
                                        "Login Failed",
                                        javax.swing.JOptionPane.WARNING_MESSAGE);
                                return;
                            }
                            userId = rs.getInt("u_id");
                            role = "user";
                            status = "Active"; // legacy path, no status column
                            String storedHash = rs.getString("password");
                            if (!PasswordUtil.verifyPassword(password, storedHash)) {
                                javax.swing.JOptionPane.showMessageDialog(this,
                                        "Invalid username or password.",
                                        "Login Failed",
                                        javax.swing.JOptionPane.WARNING_MESSAGE);
                                return;
                            }
                            loaded = true;
                        }
                    }
                } else {
                    throw roleQueryFailed;
                }
            }

            if (!loaded) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Login failed. Please try again.",
                        "Login Failed",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Block login if account is not yet approved by admin (except admins themselves)
            if (!"admin".equalsIgnoreCase(role) && !"Active".equalsIgnoreCase(status)) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Your account is pending approval by the admin. Please wait until it is set to ACTIVE.",
                        "Login Blocked",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            SessionManager.getInstance().login(userId, username, role);
            dispose();
            if ("admin".equalsIgnoreCase(role)) {
                DashboardP mainPage = new DashboardP();
                mainPage.setLocationRelativeTo(null);
                mainPage.setVisible(true);
            } else {
                UserHome userPage = new UserHome();
                userPage.setLocationRelativeTo(null);
                userPage.setVisible(true);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Database error: " + e.getMessage(),
                "Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    private void openRegisterFrame() {
        dispose();
        Register registerFrame = new Register();
        registerFrame.setLocationRelativeTo(null);
        registerFrame.setVisible(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        MainFrame = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        UsernameText = new javax.swing.JLabel();
        UsernameField = new javax.swing.JTextField();
        PasswordText = new javax.swing.JLabel();
        PasswordField = new javax.swing.JTextField();
        LoginBtnPanel = new javax.swing.JPanel();
        LoginText = new javax.swing.JLabel();
        RegisterPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        Welcoming = new javax.swing.JLabel();
        Extra = new javax.swing.JLabel();
        background = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        MainFrame.setBackground(new java.awt.Color(153, 204, 255));
        MainFrame.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 153, 153));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        UsernameText.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        UsernameText.setForeground(new java.awt.Color(255, 255, 255));
        UsernameText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        UsernameText.setText("USERNAME");
        jPanel3.add(UsernameText, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 90, 420, 20));

        UsernameField.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        UsernameField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        UsernameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UsernameFieldActionPerformed(evt);
            }
        });
        jPanel3.add(UsernameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 120, 300, 30));

        PasswordText.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        PasswordText.setForeground(new java.awt.Color(255, 255, 255));
        PasswordText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        PasswordText.setText("PASSWORD");
        jPanel3.add(PasswordText, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 180, 420, 20));

        PasswordField.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        PasswordField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        PasswordField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PasswordFieldActionPerformed(evt);
            }
        });
        jPanel3.add(PasswordField, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 210, 300, 30));

        LoginBtnPanel.setBackground(new java.awt.Color(204, 204, 204));
        LoginBtnPanel.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        LoginText.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        LoginText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LoginText.setText("LOGIN");
        LoginText.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout LoginBtnPanelLayout = new javax.swing.GroupLayout(LoginBtnPanel);
        LoginBtnPanel.setLayout(LoginBtnPanelLayout);
        LoginBtnPanelLayout.setHorizontalGroup(
            LoginBtnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, LoginBtnPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(LoginText, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        LoginBtnPanelLayout.setVerticalGroup(
            LoginBtnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, LoginBtnPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(LoginText, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jPanel3.add(LoginBtnPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 260, 130, 30));

        RegisterPanel.setBackground(new java.awt.Color(255, 153, 153));

        jLabel1.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("REGISTER");

        javax.swing.GroupLayout RegisterPanelLayout = new javax.swing.GroupLayout(RegisterPanel);
        RegisterPanel.setLayout(RegisterPanelLayout);
        RegisterPanelLayout.setHorizontalGroup(
            RegisterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
        );
        RegisterPanelLayout.setVerticalGroup(
            RegisterPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
        );

        jPanel3.add(RegisterPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 330, 420, 40));

        Welcoming.setBackground(new java.awt.Color(255, 255, 255));
        Welcoming.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        Welcoming.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Welcoming.setText("Welcome to Weltic Motorcycle");
        jPanel3.add(Welcoming, new org.netbeans.lib.awtextra.AbsoluteConstraints(-1, 30, 420, 40));

        Extra.setBackground(new java.awt.Color(255, 255, 255));
        Extra.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        Extra.setForeground(new java.awt.Color(255, 255, 255));
        Extra.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Extra.setText("Doesn't have an account? ");
        jPanel3.add(Extra, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 310, 180, -1));

        MainFrame.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 0, 420, 500));

        background.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        background.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/Logo with Blue and Grey Color Theme (6).png"))); // NOI18N
        MainFrame.add(background, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, -20, 390, 610));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(MainFrame, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(MainFrame, javax.swing.GroupLayout.PREFERRED_SIZE, 499, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void UsernameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UsernameFieldActionPerformed
    }//GEN-LAST:event_UsernameFieldActionPerformed

    private void PasswordFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PasswordFieldActionPerformed
    }//GEN-LAST:event_PasswordFieldActionPerformed

    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LoginPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new LoginPage().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Extra;
    private javax.swing.JPanel LoginBtnPanel;
    private javax.swing.JLabel LoginText;
    private javax.swing.JPanel MainFrame;
    private javax.swing.JTextField PasswordField;
    private javax.swing.JLabel PasswordText;
    private javax.swing.JPanel RegisterPanel;
    private javax.swing.JTextField UsernameField;
    private javax.swing.JLabel UsernameText;
    private javax.swing.JLabel Welcoming;
    private javax.swing.JLabel background;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel3;
    // End of variables declaration//GEN-END:variables
}
