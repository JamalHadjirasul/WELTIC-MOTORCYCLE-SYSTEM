package Main;

import Configuration.ConnectionConfig;
import Configuration.PasswordUtil;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JLabel;

public class Register extends javax.swing.JFrame {

    /** Null-safe icon setter to avoid ImageIcon NPE when a resource is missing. */
    private static void setIconIfPresent(JLabel label, String path) {
        if (label == null || path == null) return;
        java.net.URL url = Register.class.getResource(path);
        if (url != null) {
            label.setIcon(new javax.swing.ImageIcon(url));
        }
    }

    public Register() {
        initComponents();
        setupPanelListeners();
    }

    private void setupPanelListeners() {
        Cursor handCursor = new Cursor(Cursor.HAND_CURSOR);

        LoginBtnPanel.setCursor(handCursor);
        LoginBtnPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performRegister();
            }
        });
    }

    private void performRegister() {
        String username = UsernameField.getText().trim();
        String email = EmailField.getText().trim();
        String name = NameField.getText().trim();
        String password = PasswordField.getText().trim();

        if (username.isEmpty() || email.isEmpty() || name.isEmpty() || password.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Please fill in all fields.",
                "Registration",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = null;
        try {
            conn = ConnectionConfig.getConnection();
            try (PreparedStatement checkUser = conn.prepareStatement("SELECT u_id FROM users WHERE username = ?")) {
                checkUser.setString(1, username);
                try (ResultSet rs = checkUser.executeQuery()) {
                    if (rs.next()) {
                        javax.swing.JOptionPane.showMessageDialog(this,
                            "Username already exists. Please choose another.",
                            "Registration",
                            javax.swing.JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement checkEmail = conn.prepareStatement("SELECT u_id FROM users WHERE email = ?")) {
                checkEmail.setString(1, email);
                try (ResultSet rs = checkEmail.executeQuery()) {
                    if (rs.next()) {
                        javax.swing.JOptionPane.showMessageDialog(this,
                            "Email already registered. Please use another or log in.",
                            "Registration",
                            javax.swing.JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            String hashed = PasswordUtil.hashPassword(password);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (username, email, name, password, status) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, username);
                ps.setString(2, email);
                ps.setString(3, name);
                ps.setString(4, hashed);
                // New users must be approved by admin before login
                ps.setString(5, "Pending");
                ps.executeUpdate();
            }
            javax.swing.JOptionPane.showMessageDialog(this,
                "Registration successful! Your account is pending admin approval before you can log in.",
                "Registration",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
            dispose();
            LoginPage mainframe = new LoginPage();
            mainframe.setLocationRelativeTo(null);
            mainframe.setVisible(true);
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Database error: " + e.getMessage(),
                "Error",
                javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            ConnectionConfig.close(conn);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        MainFrame = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        Welcoming1 = new javax.swing.JLabel();
        Welcoming2 = new javax.swing.JLabel();
        EnterUsernameText = new javax.swing.JLabel();
        UsernameField = new javax.swing.JTextField();
        EnterEmailText = new javax.swing.JLabel();
        EmailField = new javax.swing.JTextField();
        EnterNameTest = new javax.swing.JLabel();
        NameField = new javax.swing.JTextField();
        EnterPasswordText = new javax.swing.JLabel();
        PasswordField = new javax.swing.JTextField();
        LoginBtnPanel = new javax.swing.JPanel();
        LoginText = new javax.swing.JLabel();
        UsernameSep = new javax.swing.JSeparator();
        EmailSep = new javax.swing.JSeparator();
        NameSeo = new javax.swing.JSeparator();
        PasswordSep = new javax.swing.JSeparator();
        Welcoming3 = new javax.swing.JLabel();
        background = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        MainFrame.setBackground(new java.awt.Color(153, 204, 255));
        MainFrame.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 153, 153));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        Welcoming1.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        Welcoming1.setForeground(new java.awt.Color(255, 255, 255));
        Welcoming1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Welcoming1.setText("Please fill out the form to complete");
        jPanel3.add(Welcoming1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 380, 430, -1));

        Welcoming2.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        Welcoming2.setForeground(new java.awt.Color(255, 255, 255));
        Welcoming2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Welcoming2.setText("Registration, Thank you!");
        jPanel3.add(Welcoming2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 400, 430, -1));

        EnterUsernameText.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        EnterUsernameText.setForeground(new java.awt.Color(255, 255, 255));
        EnterUsernameText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EnterUsernameText.setText("USERNAME");
        jPanel3.add(EnterUsernameText, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 430, 20));

        UsernameField.setBackground(new java.awt.Color(255, 153, 153));
        UsernameField.setForeground(new java.awt.Color(255, 255, 255));
        UsernameField.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        UsernameField.setBorder(null);
        UsernameField.setCaretColor(new java.awt.Color(255, 255, 255));
        UsernameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UsernameFieldActionPerformed(evt);
            }
        });
        jPanel3.add(UsernameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 140, 240, 20));

        EnterEmailText.setBackground(new java.awt.Color(255, 255, 255));
        EnterEmailText.setForeground(new java.awt.Color(255, 255, 255));
        EnterEmailText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EnterEmailText.setText("EMAIL");
        jPanel3.add(EnterEmailText, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 170, 430, 20));

        EmailField.setBackground(new java.awt.Color(255, 153, 153));
        EmailField.setForeground(new java.awt.Color(255, 255, 255));
        EmailField.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        EmailField.setBorder(null);
        EmailField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EmailFieldActionPerformed(evt);
            }
        });
        jPanel3.add(EmailField, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 190, 240, 20));

        EnterNameTest.setForeground(new java.awt.Color(255, 255, 255));
        EnterNameTest.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EnterNameTest.setText("NAME");
        jPanel3.add(EnterNameTest, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 220, 430, 20));

        NameField.setBackground(new java.awt.Color(255, 153, 153));
        NameField.setForeground(new java.awt.Color(255, 255, 255));
        NameField.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        NameField.setBorder(null);
        NameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NameFieldActionPerformed(evt);
            }
        });
        jPanel3.add(NameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 240, 240, 20));

        EnterPasswordText.setForeground(new java.awt.Color(255, 255, 255));
        EnterPasswordText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EnterPasswordText.setText("PASSWORD");
        jPanel3.add(EnterPasswordText, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 270, 430, 20));

        PasswordField.setBackground(new java.awt.Color(255, 153, 153));
        PasswordField.setForeground(new java.awt.Color(255, 255, 255));
        PasswordField.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        PasswordField.setBorder(null);
        PasswordField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PasswordFieldActionPerformed(evt);
            }
        });
        jPanel3.add(PasswordField, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 290, 240, 20));

        LoginBtnPanel.setBackground(new java.awt.Color(255, 153, 153));

        LoginText.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        LoginText.setForeground(new java.awt.Color(255, 255, 255));
        LoginText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LoginText.setText("REGISTER");
        LoginText.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout LoginBtnPanelLayout = new javax.swing.GroupLayout(LoginBtnPanel);
        LoginBtnPanel.setLayout(LoginBtnPanelLayout);
        LoginBtnPanelLayout.setHorizontalGroup(
            LoginBtnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(LoginText, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
        );
        LoginBtnPanelLayout.setVerticalGroup(
            LoginBtnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, LoginBtnPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LoginText, javax.swing.GroupLayout.DEFAULT_SIZE, 18, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.add(LoginBtnPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 320, 180, 40));

        UsernameSep.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(UsernameSep, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 160, 240, 10));

        EmailSep.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(EmailSep, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 210, 240, -1));

        NameSeo.setForeground(new java.awt.Color(255, 255, 255));
        jPanel3.add(NameSeo, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 260, 240, 10));

        PasswordSep.setForeground(new java.awt.Color(255, 255, 255));
        PasswordSep.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jPanel3.add(PasswordSep, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 310, 240, 10));

        Welcoming3.setBackground(new java.awt.Color(255, 255, 255));
        Welcoming3.setFont(new java.awt.Font("Cambria", 1, 24)); // NOI18N
        Welcoming3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        Welcoming3.setText("Welcome to Weltic Motorcycle");
        jPanel3.add(Welcoming3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 50, 430, 40));

        MainFrame.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 0, 430, 500));

        background.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(background, "/Images/Logo with Blue and Grey Color Theme (6).png");
        MainFrame.add(background, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, -20, 390, 610));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(MainFrame, javax.swing.GroupLayout.PREFERRED_SIZE, 840, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(MainFrame, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void UsernameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UsernameFieldActionPerformed
    }//GEN-LAST:event_UsernameFieldActionPerformed

    private void PasswordFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PasswordFieldActionPerformed
    }//GEN-LAST:event_PasswordFieldActionPerformed

    private void EmailFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EmailFieldActionPerformed
    }//GEN-LAST:event_EmailFieldActionPerformed

    private void NameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NameFieldActionPerformed
    }//GEN-LAST:event_NameFieldActionPerformed

    /** Always start with login; do not open register directly when running this class. */
    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(Register.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new LoginPage().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField EmailField;
    private javax.swing.JSeparator EmailSep;
    private javax.swing.JLabel EnterEmailText;
    private javax.swing.JLabel EnterNameTest;
    private javax.swing.JLabel EnterPasswordText;
    private javax.swing.JLabel EnterUsernameText;
    private javax.swing.JPanel LoginBtnPanel;
    private javax.swing.JLabel LoginText;
    private javax.swing.JPanel MainFrame;
    private javax.swing.JTextField NameField;
    private javax.swing.JSeparator NameSeo;
    private javax.swing.JTextField PasswordField;
    private javax.swing.JSeparator PasswordSep;
    private javax.swing.JTextField UsernameField;
    private javax.swing.JSeparator UsernameSep;
    private javax.swing.JLabel Welcoming1;
    private javax.swing.JLabel Welcoming2;
    private javax.swing.JLabel Welcoming3;
    private javax.swing.JLabel background;
    private javax.swing.JPanel jPanel3;
    // End of variables declaration//GEN-END:variables
}
