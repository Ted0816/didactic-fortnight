package attendance_system;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseConfig — Configures and initializes the SQLite church.db database.
 *
 * Responsibilities:
 *  1. Register the SQLite JDBC driver.
 *  2. Resolve the path to church.db (placed alongside the running JAR / project).
 *  3. Create the `members` table if it does not exist.
 *  4. Expose a static getConnection() method used by MemberRepository.
 *
 * Usage:
 *   DatabaseConfig.init();                  // call once at app start
 *   Connection c = DatabaseConfig.getConnection();  // get a live connection
 */
public class DatabaseConfig {

    // ── DB file path ─────────────────────────────────────────────────────────
    // Stored next to the project / JAR.  Change to an absolute path if needed.
    private static final String DB_FILE = "church.db";
    private static final String DB_URL  = "jdbc:sqlite:" + DB_FILE;

    /** DDL — creates the members table on first run. */
    private static final String CREATE_MEMBERS_TABLE = """
        CREATE TABLE IF NOT EXISTS members (
            id              INTEGER PRIMARY KEY AUTOINCREMENT,
            name            TEXT    NOT NULL,
            dob             TEXT,
            baptism_date    TEXT,
            membership_date TEXT,
            department      TEXT,
            address         TEXT,
            status          TEXT,
            ministry        TEXT,
            photo_path      TEXT
        );
        """;

    // ── Private constructor — utility class only ───────────────────────────
    private DatabaseConfig() {}

    /**
     * Initialises the database: registers the driver and creates the table.
     * Also runs non-destructive ALTER TABLE migrations for new columns.
     * Call this once from your application entry-point before any queries.
     */
    public static void init() {
        try {
            // Explicit driver registration (safe for older JDBC setups)
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ex) {
            System.err.println("[DatabaseConfig] SQLite JDBC driver not found. "
                + "Make sure sqlite-jdbc-*.jar is on the classpath.");
            return;
        }

        System.out.println("[DatabaseConfig] Initialising church.db → " + resolvedPath());

        try (Connection conn = getConnection();
             Statement  stmt = conn.createStatement()) {

            stmt.execute(CREATE_MEMBERS_TABLE);
            System.out.println("[DatabaseConfig] members table ready.");

            // Non-destructive migrations — silently ignored if column already exists
            migrateAddColumn(stmt, "address",    "TEXT");
            migrateAddColumn(stmt, "status",     "TEXT");
            migrateAddColumn(stmt, "ministry",   "TEXT");
            migrateAddColumn(stmt, "photo_path", "TEXT");

        } catch (SQLException ex) {
            System.err.println("[DatabaseConfig] Schema init failed: " + ex.getMessage());
        }
    }

    /**
     * Opens and returns a new JDBC Connection to church.db.
     * The caller is responsible for closing the connection (use try-with-resources).
     *
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /** Returns the canonical path of the DB file for logging purposes. */
    private static String resolvedPath() {
        try { return new File(DB_FILE).getCanonicalPath(); }
        catch (Exception ex) { return DB_FILE; }
    }

    /**
     * Attempts to add a column to the members table.
     * SQLite raises an error if the column already exists — we swallow it
     * so this method is safe to call on every startup.
     */
    private static void migrateAddColumn(Statement stmt, String col, String type) {
        try {
            stmt.execute("ALTER TABLE members ADD COLUMN " + col + " " + type + ";");
            System.out.println("[DatabaseConfig] Migration: added column '" + col + "'.");
        } catch (SQLException ignored) {
            // Column already exists — safe to ignore
        }
    }
}
