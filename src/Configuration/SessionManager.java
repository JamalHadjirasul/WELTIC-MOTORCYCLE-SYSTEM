/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 *//*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Configuration;

import java.awt.Window;
import Main.LoginPage;

/**
 * Session management: login state and required-login enforcement.
 */
public class SessionManager {

    private static SessionManager instance;

    private int userId;
    private String username;
    private String role;
    private boolean loggedIn;

    // Private constructor
    private SessionManager() {
        loggedIn = false;
    }

    // Get single instance
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // Set session on login
    public void login(int userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.loggedIn = true;
    }

    // Clear session on logout
    public void logout() {
        userId = 0;
        username = null;
        role = null;
        loggedIn = false;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    /** Returns true if the current user has admin role.
     * @return  */
    public boolean isAdmin() {
        return loggedIn && role != null && "admin".equalsIgnoreCase(role);
    }

    /**
     * Required login: if the user is not logged in, closes the given window and
     * shows the login page. Call this at the start of any protected screen.
     *
     * @param currentWindow the window to close if not logged in (e.g. this);
     *                     can be null
     * @return true if logged in (proceed); false if not logged in (window closed
     *         and login shown; do not continue)
     */
    public boolean requireLogin(Window currentWindow) {
        if (loggedIn) {
            return true;
        }
        if (currentWindow != null) {
            currentWindow.dispose();
        }
        LoginPage loginPage = new LoginPage();
        loginPage.setLocationRelativeTo(null);
        loginPage.setVisible(true);
        return false;
    }

    /**
     * Required login for admin only. If not logged in or not admin, closes the
     * window and shows the login page.
     *
     * @param currentWindow the window to close if access denied; can be null
     * @return true if logged in as admin (proceed); false otherwise
     */
    public boolean requireAdminLogin(Window currentWindow) {
        if (loggedIn && isAdmin()) {
            return true;
        }
        if (currentWindow != null) {
            currentWindow.dispose();
        }
        LoginPage loginPage = new LoginPage();
        loginPage.setLocationRelativeTo(null);
        loginPage.setVisible(true);
        return false;
    }
}