package Main;

import Configuration.SessionManager;
import InternalPages.AdminPage;
import InternalPages.SoldMotor;
import InternalPages.Motorcycle;
import java.awt.Cursor;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JInternalFrame;
import java.awt.Color;
import javax.swing.JLabel;

public class DashboardP extends javax.swing.JFrame {
    
    Color navcolor = new Color(204,204,255);
    Color bodycolor = new Color(153,153,255);
    Color staycolor = new Color(153,153,255);

    /** Null-safe icon setter to avoid ImageIcon NPE when a resource is missing. */
    private static void setIconIfPresent(JLabel label, String path) {
        if (label == null || path == null) return;
        java.net.URL url = DashboardP.class.getResource(path);
        if (url != null) {
            label.setIcon(new javax.swing.ImageIcon(url));
        }
    }
    
    public DashboardP() {
        initComponents();
        if (!SessionManager.getInstance().requireAdminLogin(this)) {
            return;
        }
        setupPanelListeners();
        setupDesktopResizeListener();
    }

    private void setupDesktopResizeListener() {
        jDesktopPane1.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitAllInternalFrames();
            }
        });
    }

    private void fitAllInternalFrames() {
        int w = jDesktopPane1.getWidth();
        int h = jDesktopPane1.getHeight();
        for (JInternalFrame frame : jDesktopPane1.getAllFrames()) {
            if (frame.isVisible()) {
                frame.setBounds(0, 0, w, h);
            }
        }
    }

    private void setupPanelListeners() {
        Cursor handCursor = new Cursor(Cursor.HAND_CURSOR);

        TRANSPORTATION.setCursor(handCursor);
        TRANSPORTATION.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openInternalFrame(new Motorcycle());
            }
        });

        BOOKINGS.setCursor(handCursor);
        BOOKINGS.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openInternalFrame(new SoldMotor());
            }
        });

        SETTINGS.setCursor(handCursor);
        SETTINGS.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openInternalFrame(new AdminPage());
            }
        });

        LogoutPanel.setCursor(handCursor);
        LogoutPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performLogout();
            }
        });
    }

    private void openInternalFrame(JInternalFrame frame) {
        jDesktopPane1.add(frame);
        frame.setBounds(0, 0, jDesktopPane1.getWidth(), jDesktopPane1.getHeight());
        frame.setVisible(true);
        try {
            frame.setSelected(true);
        } catch (java.beans.PropertyVetoException ex) { }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        MainPanel = new javax.swing.JPanel();
        DashPanel = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        TRANSPORTATION = new javax.swing.JPanel();
        TRANSTEXT = new javax.swing.JLabel();
        BOOKINGS = new javax.swing.JPanel();
        BOOKINGTEXT = new javax.swing.JLabel();
        SETTINGS = new javax.swing.JPanel();
        SETTINGSTEXT = new javax.swing.JLabel();
        LogoutPanel = new javax.swing.JPanel();
        LogoutText = new javax.swing.JLabel();
        jDesktopPane1 = new javax.swing.JDesktopPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        MainPanel.setBackground(new java.awt.Color(255, 255, 255));
        MainPanel.setBorder(new javax.swing.border.MatteBorder(null));
        MainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        DashPanel.setBackground(new java.awt.Color(153, 204, 255));
        DashPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Images/Logo with Blue and Grey Color Theme.png"))); // NOI18N
        jLabel4.setText("jLabel4");
        DashPanel.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 150, 120));

        jLabel2.setFont(new java.awt.Font("Bahnschrift", 1, 18)); // NOI18N
        jLabel2.setText("WELTIC");
        DashPanel.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 50, 130, 20));

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("MOTORCYCLE");
        DashPanel.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 70, 140, 20));

        TRANSPORTATION.setBackground(new java.awt.Color(153, 153, 153));
        TRANSPORTATION.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TRANSPORTATIONMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                TRANSPORTATIONMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                TRANSPORTATIONMouseExited(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                TRANSPORTATIONMousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                TRANSPORTATIONMouseReleased(evt);
            }
        });

        TRANSTEXT.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        TRANSTEXT.setForeground(new java.awt.Color(255, 255, 255));
        TRANSTEXT.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TRANSTEXT.setText("MOTORCYCLE SHOP");

        javax.swing.GroupLayout TRANSPORTATIONLayout = new javax.swing.GroupLayout(TRANSPORTATION);
        TRANSPORTATION.setLayout(TRANSPORTATIONLayout);
        TRANSPORTATIONLayout.setHorizontalGroup(
            TRANSPORTATIONLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, TRANSPORTATIONLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(TRANSTEXT, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        TRANSPORTATIONLayout.setVerticalGroup(
            TRANSPORTATIONLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, TRANSPORTATIONLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(TRANSTEXT, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        DashPanel.add(TRANSPORTATION, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 40, 150, -1));

        BOOKINGS.setBackground(new java.awt.Color(153, 153, 153));
        BOOKINGS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                BOOKINGSMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                BOOKINGSMouseExited(evt);
            }
        });

        BOOKINGTEXT.setBackground(new java.awt.Color(153, 153, 153));
        BOOKINGTEXT.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        BOOKINGTEXT.setForeground(new java.awt.Color(255, 255, 255));
        BOOKINGTEXT.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        BOOKINGTEXT.setText("SOLD");

        javax.swing.GroupLayout BOOKINGSLayout = new javax.swing.GroupLayout(BOOKINGS);
        BOOKINGS.setLayout(BOOKINGSLayout);
        BOOKINGSLayout.setHorizontalGroup(
            BOOKINGSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BOOKINGTEXT, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );
        BOOKINGSLayout.setVerticalGroup(
            BOOKINGSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(BOOKINGTEXT, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE)
        );

        DashPanel.add(BOOKINGS, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 40, 150, 50));

        SETTINGS.setBackground(new java.awt.Color(153, 153, 153));
        SETTINGS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                SETTINGSMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                SETTINGSMouseExited(evt);
            }
        });

        SETTINGSTEXT.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        SETTINGSTEXT.setForeground(new java.awt.Color(255, 255, 255));
        SETTINGSTEXT.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        SETTINGSTEXT.setText("SETTINGS");

        javax.swing.GroupLayout SETTINGSLayout = new javax.swing.GroupLayout(SETTINGS);
        SETTINGS.setLayout(SETTINGSLayout);
        SETTINGSLayout.setHorizontalGroup(
            SETTINGSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(SETTINGSTEXT, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );
        SETTINGSLayout.setVerticalGroup(
            SETTINGSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, SETTINGSLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(SETTINGSTEXT, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        DashPanel.add(SETTINGS, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 40, 150, -1));

        LogoutPanel.setBackground(new java.awt.Color(102, 102, 102));
        LogoutPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                LogoutPanelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                LogoutPanelMouseExited(evt);
            }
        });

        LogoutText.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        LogoutText.setForeground(new java.awt.Color(255, 255, 255));
        LogoutText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LogoutText.setText("LOGOUT");

        javax.swing.GroupLayout LogoutPanelLayout = new javax.swing.GroupLayout(LogoutPanel);
        LogoutPanel.setLayout(LogoutPanelLayout);
        LogoutPanelLayout.setHorizontalGroup(
            LogoutPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(LogoutText, javax.swing.GroupLayout.DEFAULT_SIZE, 149, Short.MAX_VALUE)
        );
        LogoutPanelLayout.setVerticalGroup(
            LogoutPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, LogoutPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(LogoutText, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        DashPanel.add(LogoutPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 40, -1, -1));

        MainPanel.add(DashPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1060, 120));

        javax.swing.GroupLayout jDesktopPane1Layout = new javax.swing.GroupLayout(jDesktopPane1);
        jDesktopPane1.setLayout(jDesktopPane1Layout);
        jDesktopPane1Layout.setHorizontalGroup(
            jDesktopPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1060, Short.MAX_VALUE)
        );
        jDesktopPane1Layout.setVerticalGroup(
            jDesktopPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 440, Short.MAX_VALUE)
        );

        MainPanel.add(jDesktopPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 120, 1060, 440));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(MainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 1020, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(MainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 537, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TRANSPORTATIONMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TRANSPORTATIONMouseEntered
       TRANSPORTATION.setBackground(navcolor);
    }//GEN-LAST:event_TRANSPORTATIONMouseEntered

    private void TRANSPORTATIONMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TRANSPORTATIONMouseExited
        TRANSPORTATION.setBackground(bodycolor);
    }//GEN-LAST:event_TRANSPORTATIONMouseExited

    private void TRANSPORTATIONMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TRANSPORTATIONMousePressed
        TRANSPORTATION.setBackground(navcolor);
    }//GEN-LAST:event_TRANSPORTATIONMousePressed

    private void TRANSPORTATIONMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TRANSPORTATIONMouseClicked
        TRANSPORTATION.setBackground(navcolor);
    }//GEN-LAST:event_TRANSPORTATIONMouseClicked

    private void TRANSPORTATIONMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TRANSPORTATIONMouseReleased
        TRANSPORTATION.setBackground(navcolor);// TODO add your handling code here:
    }//GEN-LAST:event_TRANSPORTATIONMouseReleased

    private void BOOKINGSMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BOOKINGSMouseEntered
        BOOKINGS.setBackground(navcolor);
    }//GEN-LAST:event_BOOKINGSMouseEntered

    private void BOOKINGSMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BOOKINGSMouseExited
        BOOKINGS.setBackground(bodycolor);
    }//GEN-LAST:event_BOOKINGSMouseExited

    private void SETTINGSMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SETTINGSMouseEntered
        SETTINGS.setBackground(navcolor);
    }//GEN-LAST:event_SETTINGSMouseEntered

    private void SETTINGSMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SETTINGSMouseExited
       SETTINGS.setBackground(bodycolor);
    }//GEN-LAST:event_SETTINGSMouseExited

    private void LogoutPanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LogoutPanelMouseEntered
        LogoutPanel.setBackground(navcolor);
    }//GEN-LAST:event_LogoutPanelMouseEntered

    private void LogoutPanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LogoutPanelMouseExited
       LogoutPanel.setBackground(bodycolor);
    }//GEN-LAST:event_LogoutPanelMouseExited

    /** Always start with login; do not open dashboard directly when running this class. */
    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(DashboardP.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new LoginPage().setVisible(true));
    }

    private void performLogout() {
        SessionManager.getInstance().logout();
        dispose();
        LoginPage loginPage = new LoginPage();
        loginPage.setLocationRelativeTo(null);
        loginPage.setVisible(true);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel BOOKINGS;
    private javax.swing.JLabel BOOKINGTEXT;
    private javax.swing.JPanel DashPanel;
    private javax.swing.JPanel LogoutPanel;
    private javax.swing.JLabel LogoutText;
    private javax.swing.JPanel MainPanel;
    private javax.swing.JPanel SETTINGS;
    private javax.swing.JLabel SETTINGSTEXT;
    private javax.swing.JPanel TRANSPORTATION;
    private javax.swing.JLabel TRANSTEXT;
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    // End of variables declaration//GEN-END:variables
}
