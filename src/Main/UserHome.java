package Main;

import Configuration.SessionManager;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JDesktopPane;
import javax.swing.JInternalFrame;
import usersInternalpages.UsermotorSettings;

/**
 * Clean user window that shows the internal page design full-screen.
 * This matches the NetBeans preview layout (no extra top dashboard bar).
 */
public class UserHome extends javax.swing.JFrame {

    private final JDesktopPane desktop = new JDesktopPane();

    public UserHome() {
        if (!SessionManager.getInstance().requireLogin(this)) {
            return;
        }

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(desktop, BorderLayout.CENTER);

        // Size close to your designed dashboard size; user can resize.
        setSize(1060, 560);

        // Fit internal frame when the window resizes
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitAllInternalFrames();
            }
        });

        openInternalFrame(new UsermotorSettings(SessionManager.getInstance().getUserId()));
    }

    private void openInternalFrame(JInternalFrame frame) {
        desktop.removeAll();
        desktop.repaint();
        desktop.add(frame);
        frame.setBounds(0, 0, desktop.getWidth(), desktop.getHeight());
        frame.setVisible(true);
        try {
            frame.setSelected(true);
        } catch (java.beans.PropertyVetoException ex) {
            // ignore
        }
    }

    private void fitAllInternalFrames() {
        int w = desktop.getWidth();
        int h = desktop.getHeight();
        for (JInternalFrame frame : desktop.getAllFrames()) {
            if (frame.isVisible()) {
                frame.setBounds(0, 0, w, h);
            }
        }
    }
}

