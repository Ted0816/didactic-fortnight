package attendance_system;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Types;

/**
 * Manages all database operations for the Attendance System
 */
public class DatabaseManager {
    // SQLite — shares the same church.db used by DatabaseConfig
    private static final String DB_URL = "jdbc:sqlite:church.db";

    public DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("[DatabaseManager] SQLite JDBC driver not found: " + e.getMessage());
        }
        initializeDatabase();
    }
    
    /**
     * Initializes the database and creates tables if they don't exist
     */
    public void initializeDatabase() {
        System.out.println("[DatabaseManager] Connecting to: " + DB_URL);
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS locations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT UNIQUE NOT NULL," +
                    "code TEXT UNIQUE NOT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS members (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "location_id INTEGER DEFAULT NULL," +
                    "name TEXT NOT NULL," +
                    "dob TEXT," +
                    "baptism_date TEXT," +
                    "membership_date TEXT," +
                    "department TEXT," +
                    "FOREIGN KEY (location_id) REFERENCES locations(id))");

            // Safe migrations
            try { stmt.executeUpdate("ALTER TABLE members ADD COLUMN department TEXT"); } catch (SQLException ignored) {}
            try { stmt.executeUpdate("ALTER TABLE members ADD COLUMN address TEXT"); } catch (SQLException ignored) {}
            try { stmt.executeUpdate("ALTER TABLE members ADD COLUMN status TEXT"); } catch (SQLException ignored) {}
            try { stmt.executeUpdate("ALTER TABLE members ADD COLUMN ministry TEXT"); } catch (SQLException ignored) {}
            try { stmt.executeUpdate("ALTER TABLE members ADD COLUMN photo_path TEXT"); } catch (SQLException ignored) {}
            try { stmt.executeUpdate("ALTER TABLE members ADD COLUMN location_id INTEGER DEFAULT NULL"); } catch (SQLException ignored) {}

            insertDefaultLocations(conn);
            normalizeLocationAndDepartmentData(conn);
            System.out.println("[DatabaseManager] Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Initialization failed: " + e.getMessage());
        }
    }

    /**
     * Normalize location names and member department values in the database.
     * Trims whitespace and upper-cases department values to a consistent form.
     */
    private void normalizeLocationAndDepartmentData(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("UPDATE locations SET name = TRIM(name) WHERE name IS NOT NULL");
            stmt.executeUpdate("UPDATE members SET department = TRIM(UPPER(department)) WHERE department IS NOT NULL");
        } catch (SQLException e) {
            System.err.println("Error normalizing data: " + e.getMessage());
        }
    }
    
    /**
     * Inserts default Simbalay locations if they don't exist
     */
    private void insertDefaultLocations(Connection conn) {
        String[] locations = {"Ruparan", "San Agustin", "Dawis", "Aplaya", "Odaca"};
        String[] codes = {"R", "S", "D", "A", "O"};
        
        for (int i = 0; i < locations.length; i++) {
            insertLocationIfNotExists(conn, locations[i], codes[i]);
        }
    }
    
    /**
     * Inserts a location if it doesn't already exist
     */
    private void insertLocationIfNotExists(Connection conn, String name, String code) {
        String sql = "INSERT OR IGNORE INTO locations (name, code) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, code);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error inserting location: " + e.getMessage());
        }
    }
    
    /**
     * Gets the location ID by name
     */
    public int getLocationId(String locationName) {
        String sql = "SELECT id FROM locations WHERE TRIM(UPPER(name)) = TRIM(UPPER(?))";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, locationName == null ? null : locationName.trim());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("id");
            System.out.println("Location not found in database: " + locationName);
        } catch (SQLException e) {
            System.err.println("Error getting location ID: " + e.getMessage());
        }
        return -1;
    }
    
    /**
     * Adds a new member to a location
     */
    public boolean addMember(String locationName, String name, String birthdate, String baptismDay, String membershipDate, String department) {
        Integer locationId = null;
        if (locationName != null) {
            int id = getLocationId(locationName);
            if (id == -1) {
                return false;
            }
            locationId = id;
        }

        String sql = "INSERT INTO members (location_id, name, dob, baptism_date, membership_date, department) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (locationId == null) pstmt.setNull(1, Types.INTEGER);
            else pstmt.setInt(1, locationId);
            pstmt.setString(2, name);
            pstmt.setString(3, birthdate == null || birthdate.trim().isEmpty() ? null : toIsoDate(birthdate));
            pstmt.setString(4, baptismDay == null || baptismDay.trim().isEmpty() ? null : toIsoDate(baptismDay));
            pstmt.setString(5, membershipDate == null || membershipDate.trim().isEmpty() ? null : toIsoDate(membershipDate));
            pstmt.setString(6, department == null ? null : department.trim().toUpperCase());
            pstmt.executeUpdate();
            System.out.println("Successfully added member: " + name + (locationName != null ? " to " + locationName : " (no location)"));
            return true;

        } catch (SQLException e) {
            System.err.println("Error adding member: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets all members for a specific location
     */
    public List<Member> getMembersByLocation(String locationName) {
        List<Member> members = new ArrayList<>();
        int locationId = getLocationId(locationName);
        
        if (locationId == -1) {
            System.out.println("No location ID found for: " + locationName + ". Returning empty list.");
            return members;
        }
        
        String sql = "SELECT id, name, dob AS birthdate, baptism_date AS baptism_day, membership_date, department, location_id, (strftime('%Y','now') - strftime('%Y', dob) - (strftime('%m-%d','now') < strftime('%m-%d', dob))) AS age FROM members WHERE location_id = ? ORDER BY name";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, locationId);
            ResultSet rs = pstmt.executeQuery();
            
            DateTimeFormatter outFmt = DateTimeFormatter.ofPattern("MMMM d, yyyy");
            while (rs.next()) {
                String bd = formatDateStr(rs.getString("birthdate"), outFmt);
                String bap = formatDateStr(rs.getString("baptism_day"), outFmt);
                String mem = formatDateStr(rs.getString("membership_date"), outFmt);
                Member member = new Member(
                        rs.getInt("id"), rs.getString("name"), bd, bap, mem,
                        rs.getString("department") != null ? rs.getString("department") : "");
                member.setLocationId(rs.getObject("location_id") != null ? rs.getInt("location_id") : null);
                member.setAge(rs.getInt("age"));
                members.add(member);
            }
            System.out.println("Fetched " + members.size() + " members for " + locationName);

        } catch (SQLException e) {
            System.err.println("Error fetching members: " + e.getMessage());
        }
        
        return members;
    }

    /**
     * Gets members for a specific location filtered by department, sorted A-Z by name
     */
    public List<Member> getMembersByLocationAndDepartment(String locationName, String department) {
        List<Member> members = new ArrayList<>();
        int locationId = getLocationId(locationName);

        if (locationId == -1) {
            return members;
        }

        String sql = "SELECT id, name, dob AS birthdate, baptism_date AS baptism_day, membership_date, department, location_id, (strftime('%Y','now') - strftime('%Y', dob) - (strftime('%m-%d','now') < strftime('%m-%d', dob))) AS age FROM members WHERE location_id = ? AND TRIM(UPPER(department)) = TRIM(UPPER(?)) ORDER BY name";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, locationId);
            pstmt.setString(2, department == null ? null : department.trim());
            ResultSet rs = pstmt.executeQuery();

            DateTimeFormatter outFmt = DateTimeFormatter.ofPattern("MMMM d, yyyy");
            while (rs.next()) {
                String bd = formatDateStr(rs.getString("birthdate"), outFmt);
                String bap = formatDateStr(rs.getString("baptism_day"), outFmt);
                String mem = formatDateStr(rs.getString("membership_date"), outFmt);
                Member member = new Member(
                        rs.getInt("id"), rs.getString("name"), bd, bap, mem,
                        rs.getString("department") != null ? rs.getString("department") : "");
                member.setLocationId(rs.getObject("location_id") != null ? rs.getInt("location_id") : null);
                member.setAge(rs.getInt("age"));
                members.add(member);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching members by department: " + e.getMessage());
        }

        return members;
    }
    
    /**
     * Updates a member's information
     */
    public boolean updateMember(int memberId, String name, String birthdate, String baptismDay, String membershipDate, String department) {
        // Backwards-compatible update: does not change location_id
        String sql = "UPDATE members SET name = ?, dob = ?, baptism_date = ?, membership_date = ?, department = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, birthdate == null || birthdate.trim().isEmpty() ? null : toIsoDate(birthdate));
            pstmt.setString(3, baptismDay == null || baptismDay.trim().isEmpty() ? null : toIsoDate(baptismDay));
            pstmt.setString(4, membershipDate == null || membershipDate.trim().isEmpty() ? null : toIsoDate(membershipDate));
            pstmt.setString(5, department == null ? null : department.trim().toUpperCase());
            pstmt.setInt(6, memberId);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error updating member: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates a member's information and optionally changes its location_id (nullable)
     */
    public boolean updateMemberWithLocation(int memberId, Integer locationId, String name, String birthdate, String baptismDay, String membershipDate, String department) {
        String sql = "UPDATE members SET location_id = ?, name = ?, dob = ?, baptism_date = ?, membership_date = ?, department = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (locationId == null) pstmt.setNull(1, Types.INTEGER);
            else pstmt.setInt(1, locationId);

            pstmt.setString(2, name);
            pstmt.setString(3, birthdate == null || birthdate.trim().isEmpty() ? null : toIsoDate(birthdate));
            pstmt.setString(4, baptismDay == null || baptismDay.trim().isEmpty() ? null : toIsoDate(baptismDay));
            pstmt.setString(5, membershipDate == null || membershipDate.trim().isEmpty() ? null : toIsoDate(membershipDate));
            pstmt.setString(6, department == null ? null : department.trim().toUpperCase());
            pstmt.setInt(7, memberId);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error updating member with location: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Deletes a member from the database
     */
    public boolean deleteMember(int memberId) {
        String sql = "DELETE FROM members WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memberId);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error deleting member: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns all members (not tied to a location) with age calculated in SQL
     */
    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT id, name, dob AS birthdate, baptism_date AS baptism_day, membership_date, department, location_id, (strftime('%Y','now') - strftime('%Y', dob) - (strftime('%m-%d','now') < strftime('%m-%d', dob))) AS age FROM members ORDER BY name";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            ResultSet rs = pstmt.executeQuery();
            DateTimeFormatter outFmt = DateTimeFormatter.ofPattern("MMMM d, yyyy");
            while (rs.next()) {
                String bd = formatDateStr(rs.getString("birthdate"), outFmt);
                String bap = formatDateStr(rs.getString("baptism_day"), outFmt);
                String mem = formatDateStr(rs.getString("membership_date"), outFmt);
                Member member = new Member(
                        rs.getInt("id"), rs.getString("name"), bd, bap, mem,
                        rs.getString("department") != null ? rs.getString("department") : "");
                member.setLocationId(rs.getObject("location_id") != null ? rs.getInt("location_id") : null);
                member.setAge(rs.getInt("age"));
                members.add(member);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching all members: " + e.getMessage());
        }

        return members;
    }

    /**
     * Get member count for a specific location (0 if none)
     */
    public int getMemberCountForLocation(String locationName) {
        int locationId = getLocationId(locationName);
        if (locationId == -1) return 0;

        String sql = "SELECT COUNT(*) AS cnt FROM members WHERE location_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, locationId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) {
            System.err.println("Error getting member count: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Gets a dynamic count for dashboard cards.
     */
    public int getDynamicCount(String category) {
        String sql;
        if ("Simbalay".equalsIgnoreCase(category)) {
            sql = "SELECT COUNT(*) AS cnt FROM members WHERE location_id IS NOT NULL";
        } else if ("FCM".equalsIgnoreCase(category) || "UFM".equalsIgnoreCase(category) || "UFW".equalsIgnoreCase(category) || "UFY".equalsIgnoreCase(category)) {
            sql = "SELECT COUNT(*) AS cnt FROM members WHERE TRIM(UPPER(department)) = ?";
        } else {
            sql = "SELECT COUNT(*) AS cnt FROM members WHERE TRIM(UPPER(ministry)) = TRIM(UPPER(?))";
        }

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (!"Simbalay".equalsIgnoreCase(category)) {
                pstmt.setString(1, category.toUpperCase());
            }
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) {
            System.err.println("Error getting dynamic count: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Helper to parse date strings into java.sql.Date. Accepts multiple formats.
     */
    /** Converts any supported date string to ISO yyyy-MM-dd for SQLite TEXT storage. */
    private String toIsoDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        dateStr = dateStr.trim();
        DateTimeFormatter[] formatters = {
            DateTimeFormatter.ofPattern("MMMM d, yyyy"),
            DateTimeFormatter.ofPattern("MMM d, yyyy"),
            DateTimeFormatter.ofPattern("M/d/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ISO_LOCAL_DATE
        };
        for (DateTimeFormatter fmt : formatters) {
            try { return LocalDate.parse(dateStr, fmt).toString(); }
            catch (DateTimeParseException ignored) {}
        }
        try { return LocalDate.parse(dateStr).toString(); }
        catch (DateTimeParseException ex) { return null; }
    }

    /** Parses an ISO yyyy-MM-dd string from SQLite and formats it for display. */
    private String formatDateStr(String raw, DateTimeFormatter outFmt) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try { return LocalDate.parse(raw.trim()).format(outFmt); }
        catch (DateTimeParseException ex) { return raw; }
    }
    
    /**
     * Adds a new custom location/page
     */
    public boolean addLocation(String name, String code) {
        String sql = "INSERT INTO locations (name, code) VALUES (?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, code.substring(0, 1).toUpperCase());
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error adding location: " + e.getMessage());
            return false;
        }
    }

    /**
     * Adds a new location by name only. If a location with the same name (case-insensitive)
     * already exists, returns true and does nothing. Returns true on successful insert.
     */
    public boolean addLocation(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        // Check existence using trimmed, case-insensitive match
        String checkSql = "SELECT id FROM locations WHERE TRIM(UPPER(name)) = TRIM(UPPER(?))";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setString(1, name.trim());
            ResultSet rs = check.executeQuery();
            if (rs.next()) return true; // already exists

            String code = name.trim().substring(0, 1).toUpperCase();
            String insert = "INSERT INTO locations (name, code) VALUES (?, ?)";
            try (PreparedStatement ins = conn.prepareStatement(insert)) {
                ins.setString(1, name.trim());
                ins.setString(2, code);
                ins.executeUpdate();
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding location (by name): " + e.getMessage());
            return false;
        }
    }

    /**
     * Update the name of a location by id. Returns true if updated.
     */
    public boolean updateLocationName(int id, String newName) {
        if (newName == null || newName.trim().isEmpty()) return false;
        String sql = "UPDATE locations SET name = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newName.trim());
            pstmt.setInt(2, id);
            int affected = pstmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating location name: " + e.getMessage());
            return false;
        }
    }

    /**
     * Transfer a member to a different location (nullable). Keeps member record.
     */
    public boolean transferMember(int memberId, Integer newLocationId) {
        String sql = "UPDATE members SET location_id = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (newLocationId == null) pstmt.setNull(1, Types.INTEGER);
            else pstmt.setInt(1, newLocationId);
            pstmt.setInt(2, memberId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error transferring member: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a location with strategy.
     * mode: 0 = nullify members (set location_id=NULL),
     *       1 = delete members belonging to location,
     *       2 = reassign members to destLocationId (must be non-null and different)
     */
    public boolean deleteLocation(int locationId, int mode, Integer destLocationId) {
        String delLocation = "DELETE FROM locations WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            conn.setAutoCommit(false);
            try {
                if (mode == 0) {
                    try (PreparedStatement pNull = conn.prepareStatement("UPDATE members SET location_id = NULL WHERE location_id = ?")) {
                        pNull.setInt(1, locationId);
                        pNull.executeUpdate();
                    }
                } else if (mode == 1) {
                    try (PreparedStatement pDelMembers = conn.prepareStatement("DELETE FROM members WHERE location_id = ?")) {
                        pDelMembers.setInt(1, locationId);
                        pDelMembers.executeUpdate();
                    }
                } else if (mode == 2) {
                    if (destLocationId == null) throw new SQLException("Destination location required for reassign mode");
                    try (PreparedStatement pReassign = conn.prepareStatement("UPDATE members SET location_id = ? WHERE location_id = ?")) {
                        pReassign.setInt(1, destLocationId);
                        pReassign.setInt(2, locationId);
                        pReassign.executeUpdate();
                    }
                } else {
                    throw new SQLException("Unknown delete mode: " + mode);
                }

                try (PreparedStatement pDel = conn.prepareStatement(delLocation)) {
                    pDel.setInt(1, locationId);
                    pDel.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                System.err.println("Error deleting location (with strategy): " + ex.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting location: " + e.getMessage());
            return false;
        }
    }

    /**
     * Backwards-compatible convenience method: nullify members and delete location.
     */
    public boolean deleteLocation(int locationId) {
        return deleteLocation(locationId, 0, null);
    }

    /**
     * Returns a list of all location names
     */
    public List<String> getAllLocationNames() {
        List<String> names = new ArrayList<>();
        String sql = "SELECT name FROM locations ORDER BY name";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching locations: " + e.getMessage());
        }
        return names;
    }
}
