package attendance_system;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Member — Core data model for the Church Management System.
 *
 * Stores dates as LocalDate internally for accurate age calculation,
 * but exposes String-returning getters (getMembershipDate, getBirthdate,
 * getBaptismDay) for full backward compatibility with DatabaseManager,
 * Attendance_System, and SimbalaySectionView.
 *
 * Age is NEVER stored; it is calculated dynamically via getAge()
 * using java.time.Period so it increments only on the exact birthday.
 */
public class Member {

    // ── Display formatter ────────────────────────────────────────────────
    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("MMMM d, yyyy");

    // ── Date parsers (same list as DatabaseManager.parseToSqlDate) ───────
    private static final DateTimeFormatter[] PARSERS = {
        DateTimeFormatter.ofPattern("MMMM d, yyyy"),
        DateTimeFormatter.ofPattern("MMM d, yyyy"),
        DateTimeFormatter.ofPattern("M/d/yyyy"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),
        DateTimeFormatter.ISO_LOCAL_DATE
    };

    // ── Fields ───────────────────────────────────────────────────────────
    private int       id;
    private String    name;
    private LocalDate dateOfBirth;      // internal – always LocalDate
    private LocalDate baptismDate;      // internal – always LocalDate
    private LocalDate membershipDate;   // internal – always LocalDate
    private String    department;
    private Integer   locationId;

    // ── Extended profile fields ──────────────────────────────────────────
    private String    address;
    private String    status;           // e.g. "Active", "Inactive"
    private String    ministry;         // e.g. "Worship", "Youth"
    private String    photoPath;        // absolute path to profile photo file

    // ═══════════════════════════════════════════════════════════════════
    //  CONSTRUCTORS
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Primary constructor: LocalDate arguments.
     * Used by MembersView seed data and any new code.
     */
    public Member(int id, String name, LocalDate dateOfBirth,
                  LocalDate baptismDate, LocalDate membershipDate,
                  String department) {
        this.id             = id;
        this.name           = name;
        this.dateOfBirth    = dateOfBirth;
        this.baptismDate    = baptismDate;
        this.membershipDate = membershipDate;
        this.department     = department;
    }

    /**
     * Convenience LocalDate constructor (no id – pre-insert).
     */
    public Member(String name, LocalDate dateOfBirth,
                  LocalDate baptismDate, LocalDate membershipDate,
                  String department) {
        this(0, name, dateOfBirth, baptismDate, membershipDate, department);
    }

    /**
     * BACKWARD-COMPATIBLE constructor: String date arguments.
     * Used by DatabaseManager (passes formatted strings from ResultSet).
     * Strings are parsed to LocalDate; null / empty → null LocalDate.
     */
    public Member(int id, String name,
                  String birthdateStr, String baptismStr, String membershipStr,
                  String department) {
        this.id             = id;
        this.name           = name;
        this.dateOfBirth    = parseDate(birthdateStr);
        this.baptismDate    = parseDate(baptismStr);
        this.membershipDate = parseDate(membershipStr);
        this.department     = department;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  AGE (dynamic – never stored)
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Exact age as of today. Increments only on / after the birthday.
     * Returns 0 when dateOfBirth is null.
     */
    public int getAge() {
        if (dateOfBirth == null) return 0;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    /**
     * No-op kept for backward compatibility with DatabaseManager which
     * previously called member.setAge(rs.getInt("age")).
     * Age is now always computed dynamically; this call is silently ignored.
     */
    public void setAge(int age) { /* no-op – age is dynamic */ }

    // ═══════════════════════════════════════════════════════════════════
    //  STRING GETTERS  (backward-compatible — return formatted strings)
    //  Used by: SimbalaySectionView, Attendance_System, DatabaseManager
    // ═══════════════════════════════════════════════════════════════════

    /** Returns dateOfBirth as "April 14, 2010", or "" if null. */
    public String getBirthdate() {
        return dateOfBirth == null ? "" : dateOfBirth.format(DISPLAY_FMT);
    }

    /** Returns baptismDate as "April 14, 2010", or "" if null. */
    public String getBaptismDay() {
        return baptismDate == null ? "" : baptismDate.format(DISPLAY_FMT);
    }

    /**
     * Returns membershipDate as "April 14, 2010", or "" if null.
     *
     * This is a String getter — backward-compatible with all existing code
     * that does: member.getMembershipDate() != null && !member.getMembershipDate().isEmpty()
     *
     * MembersView uses getMembershipLocalDate() for the LocalDate column.
     */
    public String getMembershipDate() {
        return membershipDate == null ? "" : membershipDate.format(DISPLAY_FMT);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  LOCALDATE GETTERS  (used by MembersView TableView cell factories)
    // ═══════════════════════════════════════════════════════════════════

    public LocalDate getDateOfBirthLocal()    { return dateOfBirth; }
    public LocalDate getBaptismLocalDate()    { return baptismDate; }
    public LocalDate getMembershipLocalDate() { return membershipDate; }

    // ── Setters for LocalDate fields ─────────────────────────────────────
    public void setDateOfBirth(LocalDate d)    { this.dateOfBirth    = d; }
    public void setBaptismDate(LocalDate d)    { this.baptismDate    = d; }
    public void setMembershipDate(LocalDate d) { this.membershipDate = d; }

    // ═══════════════════════════════════════════════════════════════════
    //  STANDARD GETTERS / SETTERS
    // ═══════════════════════════════════════════════════════════════════

    public int     getId()                    { return id; }
    public void    setId(int id)              { this.id = id; }

    public String  getName()                  { return name; }
    public void    setName(String name)       { this.name = name; }

    public String  getDepartment()            { return department; }
    public void    setDepartment(String dept) { this.department = dept; }

    public Integer getLocationId()            { return locationId; }
    public void    setLocationId(Integer id)  { this.locationId = id; }

    // ── Extended profile getters / setters ───────────────────────────────
    public String  getAddress()               { return address; }
    public void    setAddress(String addr)    { this.address = addr; }

    public String  getStatus()                { return status; }
    public void    setStatus(String s)        { this.status = s; }

    public String  getMinistry()              { return ministry; }
    public void    setMinistry(String m)      { this.ministry = m; }

    public String  getPhotoPath()             { return photoPath; }
    public void    setPhotoPath(String path)  { this.photoPath = path; }

    // ═══════════════════════════════════════════════════════════════════
    //  PRIVATE HELPER
    // ═══════════════════════════════════════════════════════════════════

    private static LocalDate parseDate(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        s = s.trim();
        for (DateTimeFormatter fmt : PARSERS) {
            try { return LocalDate.parse(s, fmt); }
            catch (DateTimeParseException ignored) {}
        }
        try { return LocalDate.parse(s); }
        catch (DateTimeParseException ignored) {}
        return null;
    }

    @Override
    public String toString() {
        return "Member{id=" + id + ", name='" + name + "', age=" + getAge()
                + ", dept='" + department + "'}";
    }
}
