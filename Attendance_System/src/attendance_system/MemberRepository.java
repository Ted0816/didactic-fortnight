package attendance_system;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * MemberRepository — SQLite-backed data-access layer for the Members page.
 *
 * Two primary operations:
 *  • saveMember(Member)              — INSERT via PreparedStatement
 *  • loadMembers()                   — SELECT all, return ObservableList<Member>
 *
 * Dates are stored in the DB as ISO-8601 strings (yyyy-MM-dd) and converted
 * back to LocalDate on load.  The TableView cell factories in MembersView
 * then format them as "Month DD, YYYY" (e.g. "April 14, 2010").
 */
public class MemberRepository {

    // ── Date formatter for reading back from DB ───────────────────────────────
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    // ── SQL statements ──────────────────────────────────────────────────────
    private static final String INSERT_SQL =
        "INSERT INTO members (name, dob, baptism_date, membership_date, department, " +
        "address, status, ministry, photo_path) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL =
        "SELECT id, name, dob, baptism_date, membership_date, department, " +
        "address, status, ministry, photo_path " +
        "FROM members ORDER BY name";

    private static final String DELETE_SQL =
        "DELETE FROM members WHERE id = ?";

    private static final String UPDATE_SQL =
        "UPDATE members SET name = ?, dob = ?, baptism_date = ?, " +
        "membership_date = ?, department = ?, address = ?, status = ?, " +
        "ministry = ?, photo_path = ? WHERE id = ?";

    // ── Private constructor — use static methods ──────────────────────────────
    private MemberRepository() {}

    // ═══════════════════════════════════════════════════════════════════════════
    //  WRITE — saveMember
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Inserts a new member record into the database.
     *
     * Dates are written as ISO-8601 strings so SQLite stores them as TEXT
     * in a canonical, sort-friendly format (yyyy-MM-dd).
     *
     * @param m  the Member to persist (id is ignored; the DB auto-assigns one)
     * @return   true if the INSERT succeeded, false on error
     */
    public static boolean saveMember(Member m) {
        if (m == null || m.getName() == null || m.getName().isBlank()) {
            System.err.println("[MemberRepository] saveMember: name is required.");
            return false;
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {

            ps.setString(1, m.getName().trim());
            ps.setString(2, toIso(m.getDateOfBirthLocal()));
            ps.setString(3, toIso(m.getBaptismLocalDate()));
            ps.setString(4, toIso(m.getMembershipLocalDate()));
            ps.setString(5, m.getDepartment() != null
                            ? m.getDepartment().trim().toUpperCase() : null);
            ps.setString(6, m.getAddress());
            ps.setString(7, m.getStatus());
            ps.setString(8, m.getMinistry());
            ps.setString(9, m.getPhotoPath());

            ps.executeUpdate();
            System.out.println("[MemberRepository] Saved: " + m.getName());
            return true;

        } catch (SQLException ex) {
            System.err.println("[MemberRepository] saveMember error: " + ex.getMessage());
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  READ — loadMembers
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Fetches all members from the database and converts each row into a
     * {@link Member} object with proper {@link LocalDate} fields.
     *
     * <p>The returned list is an {@link ObservableList} so it can be passed
     * directly to a JavaFX {@code TableView.setItems()}.</p>
     *
     * @return observable list of all members (empty list on error, never null)
     */
    public static ObservableList<Member> loadMembers() {
        ObservableList<Member> list = FXCollections.observableArrayList();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int       id         = rs.getInt("id");
                String    name       = rs.getString("name");
                LocalDate dob        = parseIso(rs.getString("dob"));
                LocalDate baptism    = parseIso(rs.getString("baptism_date"));
                LocalDate membership = parseIso(rs.getString("membership_date"));
                String    dept       = rs.getString("department");

                Member member = new Member(id, name, dob, baptism, membership, dept);
                member.setAddress(rs.getString("address"));
                member.setStatus(rs.getString("status"));
                member.setMinistry(rs.getString("ministry"));
                member.setPhotoPath(rs.getString("photo_path"));
                list.add(member);
            }

            System.out.println("[MemberRepository] Loaded " + list.size() + " member(s).");

        } catch (SQLException ex) {
            System.err.println("[MemberRepository] loadMembers error: " + ex.getMessage());
        }

        return list;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UPDATE
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Updates an existing member record by id.
     *
     * @param m  the Member containing the updated data (m.getId() must be valid)
     * @return   true if the UPDATE succeeded
     */
    public static boolean updateMember(Member m) {
        if (m == null) return false;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, m.getName() != null ? m.getName().trim() : "");
            ps.setString(2, toIso(m.getDateOfBirthLocal()));
            ps.setString(3, toIso(m.getBaptismLocalDate()));
            ps.setString(4, toIso(m.getMembershipLocalDate()));
            ps.setString(5, m.getDepartment() != null
                            ? m.getDepartment().trim().toUpperCase() : null);
            ps.setString(6, m.getAddress());
            ps.setString(7, m.getStatus());
            ps.setString(8, m.getMinistry());
            ps.setString(9, m.getPhotoPath());
            ps.setInt(10, m.getId());

            int rows = ps.executeUpdate();
            System.out.println("[MemberRepository] Updated id=" + m.getId() + " rows=" + rows);
            return rows > 0;

        } catch (SQLException ex) {
            System.err.println("[MemberRepository] updateMember error: " + ex.getMessage());
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DELETE
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Deletes a member by primary key.
     *
     * @param id  the member's database id
     * @return    true if a row was deleted
     */
    public static boolean deleteMember(int id) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println("[MemberRepository] Deleted id=" + id + " rows=" + rows);
            return rows > 0;

        } catch (SQLException ex) {
            System.err.println("[MemberRepository] deleteMember error: " + ex.getMessage());
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Converts a {@link LocalDate} to an ISO-8601 string (yyyy-MM-dd).
     * Returns {@code null} if the date is {@code null}.
     */
    private static String toIso(LocalDate date) {
        return date == null ? null : date.format(ISO);
    }

    /**
     * Parses an ISO-8601 string (yyyy-MM-dd) back to a {@link LocalDate}.
     * Returns {@code null} for null/blank/unparseable input — never throws.
     */
    private static LocalDate parseIso(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.trim(), ISO);
        } catch (DateTimeParseException ex) {
            System.err.println("[MemberRepository] Could not parse date: '" + s + "'");
            return null;
        }
    }
}
