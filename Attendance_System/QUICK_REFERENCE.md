# Attendance System - Quick Reference

## ⚡ Quick Start (5 Minutes)

### Prerequisites Check
- [ ] MySQL running? Go to Services → search "MySQL" → should be started
- [ ] MySQL Workbench can connect? Open it, should show Server running
- [ ] Java installed? Run: `java -version` in terminal

### 1. Create Database (In MySQL Workbench)
```sql
CREATE DATABASE attendance_system;
USE attendance_system;

CREATE TABLE locations (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) UNIQUE, code VARCHAR(10) UNIQUE);
CREATE TABLE members (id INT AUTO_INCREMENT PRIMARY KEY, location_id INT, name VARCHAR(255), birthdate VARCHAR(50), baptism_day VARCHAR(50), membership_date VARCHAR(50), FOREIGN KEY (location_id) REFERENCES locations(id));

INSERT IGNORE INTO locations (name, code) VALUES ('Ruparan','R'),('San Agustin','S'),('Dawis','D'),('Aplaya','A'),('Odaca','O');
```

### 2. Open Project in NetBeans
- File → Open Project
- Select: `c:\Users\PC\Documents\NetBeansProjects\Attendance_System`
- Press F6 to run

### 3. Test It
- Click any location box (e.g., "Ruparan")
- Click "➕ Add Member"
- Enter: Name="Test User", Birthdate="August 16, 2005"
- Click "Save Member"
- Member should appear in table ✓

---

## 📝 Date Input Examples

| Format | Example | ✓ Works? |
|--------|---------|----------|
| Word-based | August 16, 2005 | ✓ Yes |
| Abbreviated | Aug 16, 2005 | ✓ Yes |
| Numeric | 8/16/2005 | ✓ Yes |
| Padded | 08/16/2005 | ✓ Yes |
| ISO | 2005-08-16 | ✓ Yes |
| Wrong format | 16-08-2005 | ✗ Error |
| Just year | 2005 | ✗ Error |

---

## 🔧 Common Tasks

### Change MySQL Password
1. Open `src/attendance_system/DatabaseManager.java`
2. Find line 14: `private static final String DB_PASS = "root";`
3. Change "root" to your password
4. Save file
5. Press F6 to rebuild and run

### Add a New Member
1. Click location box
2. Click "➕ Add Member"
3. Enter Name (required)
4. Enter dates (optional, any format)
5. Click "Save Member"
6. ✓ Done - saved to MySQL

### Edit a Member
1. Click location box
2. Find member in table
3. Click "Edit" button
4. Modify fields
5. Click "Update Member"
6. ✓ Done - updated in MySQL

### Delete a Member
1. Click location box
2. Select member in table
3. Click "🗑️ Delete Selected"
4. Confirm deletion
5. ✓ Done - removed from MySQL

### Add New Page/Location
1. Click green "+" button
2. Enter location name
3. ✓ New page created and saved

---

## 🐛 Troubleshooting

### "Connection refused"
**Problem:** Can't connect to MySQL
**Fix:** 
- Open Services (services.msc)
- Find MySQL80 or MySQL service
- Click "Start the service"
- Restart application

### "Access denied for user 'root'"
**Problem:** Wrong password
**Fix:**
- Open MySQL Workbench
- Try to connect with your password
- Update `DatabaseManager.java` line 14
- Rebuild project

### "Table 'attendance_system.locations' doesn't exist"
**Problem:** Database not set up
**Fix:** Run the SQL commands from "Quick Start" section in MySQL Workbench

### Application starts but no data shows
**Problem:** Database not connected
**Fix:**
1. Check MySQL is running
2. Check MySQL Workbench can connect
3. Verify database credentials in DatabaseManager.java
4. Check console output for errors

### Dates showing in weird format
**Problem:** Old data or wrong format
**Fix:** 
- Always use: Month Day, Year (e.g., August 16, 2005)
- Or use any format from the table above
- Re-enter date if wrong format

---

## 📂 Important File Locations

| What | Location |
|------|----------|
| Main Code | `src/attendance_system/` |
| Project Config | `nbproject/project.properties` |
| Database Config | `src/attendance_system/DatabaseManager.java` (line 14) |
| MySQL Driver | `lib/mysql-connector-j-9.6.0.jar` |
| Setup Guide | `SETUP_GUIDE.md` |
| Changes Info | `CHANGES.md` |

---

## 🚀 Performance Tips

- ✓ Close unused applications - frees RAM
- ✓ Keep MySQL running - faster connections
- ✓ Use word-based dates - looks professional
- ✓ Backup database regularly - prevents data loss
- ✓ Check MySQL Workbench - verify data is saved

---

## 📊 Database Query Examples

### View All Members
```sql
USE attendance_system;
SELECT m.name, m.birthdate, l.name as location 
FROM members m 
JOIN locations l ON m.location_id = l.id;
```

### View Members in Ruparan Only
```sql
SELECT * FROM members WHERE location_id = 1;
```

### Delete All Members (Careful!)
```sql
DELETE FROM members;
```

### Reset Auto-Increment IDs
```sql
ALTER TABLE members AUTO_INCREMENT = 1;
```

---

## 📞 Need Help?

1. Check **SETUP_GUIDE.md** for detailed setup steps
2. Check **CHANGES.md** for what was changed
3. Read error messages carefully - they tell you what's wrong
4. Verify MySQL is running (Services.msc)
5. Check database exists in MySQL Workbench

---

## ✅ Verification Checklist

### Before Running App
- [ ] MySQL service is running
- [ ] Database `attendance_system` exists
- [ ] Tables `locations` and `members` exist
- [ ] NetBeans project loads without errors

### After First Run
- [ ] App starts without crashes
- [ ] Can click location boxes
- [ ] Can open member table
- [ ] Can add new member
- [ ] Can see member in table after adding
- [ ] Data still there after closing/reopening

### After Adding Test Member
- [ ] Member appears in table
- [ ] Can see member in MySQL Workbench
- [ ] Can edit member successfully
- [ ] Can delete member successfully
- [ ] Changes persist in database

---

**Version:** 1.0  
**Last Updated:** April 16, 2026  
**Ready to Use:** ✓ Yes
