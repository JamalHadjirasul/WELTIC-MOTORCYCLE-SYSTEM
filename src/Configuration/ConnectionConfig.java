package Configuration;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionConfig {

    private static final String DRIVER = "org.sqlite.JDBC";
    private static final String DB_FOLDER = "database";
    /** Motorcycle Shop database (sales, inventory, receipts). */
    private static final String DB_NAME = "motorcycle_shop.db";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found. Add sqlite-jdbc.jar to your project.", e);
        }
    }

    public static String getDatabasePath() {
        String base = System.getProperty("user.dir");
        File dir = new File(base, DB_FOLDER);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, DB_NAME).getAbsolutePath();
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:sqlite:" + getDatabasePath();
        Connection conn = DriverManager.getConnection(url);
        initDatabase(conn);
        return conn;
    }

    // Default starting IDs when tables are empty
    private static final int DEFAULT_USER_ID = 1;
    private static final int DEFAULT_VEHICLE_ID = 101;
    private static final int DEFAULT_BOOKING_ID = 1001;

    private static void initDatabase(Connection conn) {
        try (Statement st = conn.createStatement()) {
            st.execute(
                "CREATE TABLE IF NOT EXISTS users ("
                + "u_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "email TEXT NOT NULL, "
                + "name TEXT NOT NULL, "
                + "password TEXT NOT NULL, "
                + "role TEXT DEFAULT 'user', "
                + "status TEXT DEFAULT 'Pending', "
                + "created_at TEXT DEFAULT CURRENT_TIMESTAMP)"
            );
            // Add role column for existing databases that were created without it
            try {
                st.execute("ALTER TABLE users ADD COLUMN role TEXT DEFAULT 'user'");
            } catch (SQLException e) {
                // Column already exists
            }
            // Add status column for existing databases that were created without it
            try {
                st.execute("ALTER TABLE users ADD COLUMN status TEXT DEFAULT 'Pending'");
            } catch (SQLException e) {
                // Column already exists
            }
            st.execute(
                "CREATE TABLE IF NOT EXISTS routes ("
                + "v_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "v_type TEXT, "
                + "origin TEXT, "
                + "destination TEXT)"
            );
            st.execute(
                "CREATE TABLE IF NOT EXISTS bookings ("
                + "b_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "passenger TEXT NOT NULL, "
                + "passenger_id INTEGER REFERENCES users (u_id), "
                + "v_type TEXT, "
                + "v_id INTEGER REFERENCES routes (v_id), "
                + "route TEXT NOT NULL, "
                + "seat TEXT, "
                + "status TEXT DEFAULT 'Pending', "
                + "date TEXT DEFAULT CURRENT_TIMESTAMP, "
                + "payment_method TEXT)"
            );
            try {
                st.execute("ALTER TABLE bookings ADD COLUMN payment_method TEXT");
            } catch (SQLException e) {
                /* Column already exists in existing DB */
            }
            st.execute(
                "CREATE TABLE IF NOT EXISTS motor_inventory ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL DEFAULT 0)"
            );
            try {
                st.execute("ALTER TABLE motor_inventory ADD COLUMN image_path TEXT");
            } catch (SQLException e) {
                /* Column already exists */
            }
            try {
                st.execute("ALTER TABLE motor_inventory ADD COLUMN specs TEXT");
            } catch (SQLException e) {
                /* Column already exists */
            }
            try {
                st.execute("ALTER TABLE motor_inventory ADD COLUMN category TEXT");
            } catch (SQLException e) {
                /* Column already exists */
            }
            try {
                st.execute("ALTER TABLE motor_inventory ADD COLUMN price_label TEXT");
            } catch (SQLException e) {
                /* Column already exists */
            }
            try {
                st.execute("ALTER TABLE motor_inventory ADD COLUMN color_options TEXT");
            } catch (SQLException e) {
                /* Column already exists */
            }
            try {
                st.execute("ALTER TABLE bookings ADD COLUMN motor_color TEXT");
            } catch (SQLException e) {
                /* Column already exists */
            }
            st.execute(
                "CREATE TABLE IF NOT EXISTS motor_sold ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "motor_name TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL DEFAULT 1, "
                + "sold_date TEXT DEFAULT CURRENT_TIMESTAMP, "
                + "approval_status TEXT DEFAULT 'Approved', "
                + "passenger_id INTEGER REFERENCES users(u_id), "
                + "payment_type TEXT, "
                + "payment_channel TEXT)"
            );
            // Add new columns for existing databases
            try { st.execute("ALTER TABLE motor_sold ADD COLUMN approval_status TEXT DEFAULT 'Approved'"); } catch (SQLException e) { }
            try { st.execute("ALTER TABLE motor_sold ADD COLUMN passenger_id INTEGER REFERENCES users(u_id)"); } catch (SQLException e) { }
            try { st.execute("ALTER TABLE motor_sold ADD COLUMN payment_type TEXT"); } catch (SQLException e) { }
            try { st.execute("ALTER TABLE motor_sold ADD COLUMN payment_channel TEXT"); } catch (SQLException e) { }
            
            // Reset sequences to default values when tables are empty
            resetSequenceIfEmpty(st, "users", "u_id", DEFAULT_USER_ID);
            resetSequenceIfEmpty(st, "routes", "v_id", DEFAULT_VEHICLE_ID);
            resetSequenceIfEmpty(st, "bookings", "b_id", DEFAULT_BOOKING_ID);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database tables.", e);
        }
        applyDefaultCatalogImages(conn);
    }

    /**
     * Assigns bundled catalog photos under /Images/ to inventory rows by model name
     * (Honda Click, Smash, Yamaha Aerox, NMAX V1/V2/V3).
     */
    private static void applyDefaultCatalogImages(Connection conn) {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(
                "UPDATE motor_inventory SET image_path = '/Images/honda-click.png' "
              + "WHERE UPPER(name) LIKE '%CLICK%' AND UPPER(name) NOT LIKE '%SMASH%'");
            st.executeUpdate(
                "UPDATE motor_inventory SET image_path = '/Images/suzuki-smash.png' "
              + "WHERE UPPER(name) LIKE '%SMASH%'");
            st.executeUpdate(
                "UPDATE motor_inventory SET image_path = '/Images/yamaha-aerox.png' "
              + "WHERE UPPER(name) LIKE '%AEROX%'");
            st.executeUpdate(
                "UPDATE motor_inventory SET image_path = '/Images/yamaha-nmax-v3.png' "
              + "WHERE UPPER(name) LIKE '%NMAX%' AND UPPER(name) LIKE '%V3%'");
            st.executeUpdate(
                "UPDATE motor_inventory SET image_path = '/Images/yamaha-nmax-v2.png' "
              + "WHERE UPPER(name) LIKE '%NMAX%' AND UPPER(name) LIKE '%V2%'");
            st.executeUpdate(
                "UPDATE motor_inventory SET image_path = '/Images/yamaha-nmax-v1.png' "
              + "WHERE UPPER(name) LIKE '%NMAX%' AND UPPER(name) LIKE '%V1%'");
        } catch (SQLException ignored) {
            /* Non-fatal if table missing during migration */
        }
    }

    private static void resetSequenceIfEmpty(Statement st, String tableName, String idColumn, int defaultStartId) throws SQLException {
        // Check if the table is empty
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Table is empty, reset the sequence to start at defaultStartId
                // SQLite stores sequence info in sqlite_sequence table
                // We set seq to (defaultStartId - 1) so the next insert gets defaultStartId
                st.execute("DELETE FROM sqlite_sequence WHERE name = '" + tableName + "'");
                st.execute("INSERT INTO sqlite_sequence (name, seq) VALUES ('" + tableName + "', " + (defaultStartId - 1) + ")");
            }
        }
    }

    public static void close(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) conn.close();
            } catch (SQLException ignored) { }
        }
    }
}
