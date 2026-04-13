package Main;

import Configuration.SessionManager;
import usersInternalpages.UsermotorSettings;
import java.awt.Cursor;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JInternalFrame;
import java.awt.Color;
import javax.swing.JLabel;

public class UserDashboard extends javax.swing.JFrame {

    Color navcolor = new Color(204, 204, 255);
    Color bodycolor = new Color(153, 153, 255);

    /** Null-safe icon setter to avoid ImageIcon NPE when a resource is missing. */
    private static void setIconIfPresent(JLabel label, String path) {
        if (label == null || path == null) return;
        java.net.URL url = UserDashboard.class.getResource(path);
        if (url != null) {
            label.setIcon(new javax.swing.ImageIcon(url));
        }
    }

    public UserDashboard() {
        initComponents();
        setupPanelListeners();
        setupDesktopResizeListener();
        if (!SessionManager.getInstance().requireLogin(this)) {
            return;
        }
        // Automatically open user profile on login
        openInternalFrame(new UsermotorSettings(SessionManager.getInstance().getUserId()));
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

        ProfilePanel.setCursor(handCursor);
        ProfilePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openInternalFrame(new UsermotorSettings(SessionManager.getInstance().getUserId()));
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
        // Prevent hidden/stacked internal frames
        jDesktopPane1.removeAll();
        jDesktopPane1.repaint();
        jDesktopPane1.add(frame);
        frame.setBounds(0, 0, jDesktopPane1.getWidth(), jDesktopPane1.getHeight());
        frame.setVisible(true);
        try {
            frame.setSelected(true);
        } catch (java.beans.PropertyVetoException ex) { }
    }

    private void performLogout() {
        SessionManager.getInstance().logout();
        dispose();
        LoginPage loginPage = new LoginPage();
        loginPage.setLocationRelativeTo(null);
        loginPage.setVisible(true);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        MainPanel = new javax.swing.JPanel();
        DashPanel = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        ProfilePanel = new javax.swing.JPanel();
        ProfileText = new javax.swing.JLabel();
        LogoutPanel = new javax.swing.JPanel();
        LogoutText = new javax.swing.JLabel();
        jDesktopPane1 = new javax.swing.JDesktopPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        MainPanel.setBackground(new java.awt.Color(255, 255, 255));
        MainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        DashPanel.setBackground(new java.awt.Color(153, 204, 255));
        DashPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setIconIfPresent(jLabel4, "/Images/Logo with Blue and Grey Color Theme.png");
        jLabel4.setText("jLabel4");
        DashPanel.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 150, 120));

        jLabel2.setFont(new java.awt.Font("Bahnschrift", 1, 18));
        jLabel2.setText("WELTIC");
        DashPanel.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 50, 130, 20));

        jLabel3.setFont(new java.awt.Font("Bahnschrift", 1, 12));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("MOTORCYCLE");
        DashPanel.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 70, 140, 20));

        ProfilePanel.setBackground(new java.awt.Color(153, 153, 153));
        ProfileText.setFont(new java.awt.Font("Tahoma", 1, 11));
        ProfileText.setForeground(new java.awt.Color(255, 255, 255));
        ProfileText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ProfileText.setText("MY PROFILE");

        javax.swing.GroupLayout ProfilePanelLayout = new javax.swing.GroupLayout(ProfilePanel);
        ProfilePanel.setLayout(ProfilePanelLayout);
        ProfilePanelLayout.setHorizontalGroup(
            ProfilePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(ProfileText, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
        );
        ProfilePanelLayout.setVerticalGroup(
            ProfilePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(ProfileText, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE)
        );
        DashPanel.add(ProfilePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 40, 150, 50));

        LogoutPanel.setBackground(new java.awt.Color(102, 102, 102));
        LogoutText.setFont(new java.awt.Font("Tahoma", 1, 11));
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
            .addComponent(LogoutText, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE)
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
            .addComponent(MainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 537, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        pack();
    }

    private javax.swing.JPanel MainPanel;
    private javax.swing.JPanel DashPanel;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel ProfilePanel;
    private javax.swing.JLabel ProfileText;
    private javax.swing.JPanel LogoutPanel;
    private javax.swing.JLabel LogoutText;
    private javax.swing.JDesktopPane jDesktopPane1;
}
