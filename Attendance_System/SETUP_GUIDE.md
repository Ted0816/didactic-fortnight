# Attendance System - Setup & Configuration Guide

## Overview
Your Attendance System is now configured to use **MySQL database** with **SQL Workbench** instead of SQLite. The application has been updated with:
- **Improved date input**: Simple text fields with word-based date format (e.g., "August 16, 2005")
- **Better database support**: MySQL connectivity with proper connection handling
- **Enhanced validation**: Date parsing accepts multiple formats

## Prerequisites
Make sure you have:
1. **MySQL Server** installed and running
2. **MySQL Workbench** installed
3. **Apache NetBeans** IDE installed
4. **Java 25** or compatible JDK
5. MySQL Connector/J driver (✓ Already in project)

## Database Setup in SQL Workbench

### Step 1: Create Database
Open MySQL Workbench and run this query:

```sql
CREATE DATABASE IF NOT EXISTS attendance_system;
USE attendance_system;
```

### Step 2: Create Tables
Run these SQL commands to create the required tables:

```sql
CREATE TABLE IF NOT EXISTS locations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    code VARCHAR(10) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS members (
    id INT AUTO_INCREMENT PRIMARY KEY,
    location_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    birthdate VARCHAR(50),
    baptism_day VARCHAR(50),
    membership_date VARCHAR(50),
    FOREIGN KEY (location_id) REFERENCES locations(id)
);
```

### Step 3: Insert Default Locations
```sql
INSERT IGNORE INTO locations (name, code) VALUES
('Ruparan', 'R'),
('San Agustin', 'S'),
('Dawis', 'D'),
('Aplaya', 'A'),
('Odaca', 'O');
```

## Application Configuration

### Database Connection Settings
The application uses the following credentials (configured in `DatabaseManager.java`):
- **Host**: localhost
- **Port**: 3306
- **Database**: attendance_system
- **Username**: root
- **Password**: root

**If your MySQL password is different**, edit the file:
`src/attendance_system/DatabaseManager.java`

Find this line (line 14):
```java
private static final String DB_PASS = "root"; // Your SQL Workbench password
```

Change "root" to your actual MySQL password.

## Date Format Guide

### Supported Date Input Formats
The application accepts dates in ANY of these formats:
- `August 16, 2005` ✓ (preferred - word-based)
- `Aug 16, 2005` ✓
- `8/16/2005` ✓
- `08/16/2005` ✓
- `2005-08-16` ✓ (ISO format)

All dates are stored and displayed as: **Month Day, Year** (e.g., "August 16, 2005")

### Example Usage
When adding a new member:
- **Name**: John Doe
- **Birthdate**: August 16, 2005 (or any format above)
- **Baptism Day**: March 5, 2010
- **Membership Date**: January 20, 2015

## Running the Application

### Option 1: Using NetBeans IDE (Recommended)
1. Open the project in Apache NetBeans
2. Right-click the project → **Run** (or press F6)
3. The application will automatically:
   - Connect to MySQL
   - Create tables if they don't exist
   - Load existing members from database

### Option 2: Using Command Line
```powershell
cd c:\Users\PC\Documents\NetBeansProjects\Attendance_System
"C:\Program Files\Apache NetBeans\jdk\bin\java.exe" -jar dist/Attendance_System.jar
```

(Note: You must build the JAR first in NetBeans)

## Troubleshooting

### Error: "Connection refused"
- **Problem**: MySQL server is not running
- **Solution**: Start MySQL service in Windows Services or use MySQL Workbench

### Error: "Access denied for user 'root'"
- **Problem**: Password mismatch
- **Solution**: 
  1. Edit `DatabaseManager.java` 
  2. Change `DB_PASS` to your correct MySQL password
  3. Rebuild the project

### Error: "Database 'attendance_system' not found"
- **Problem**: Database wasn't created
- **Solution**: Follow **Database Setup** steps above in SQL Workbench

### Members not appearing in table
- **Problem**: Database connection failed silently
- **Solution**: 
  1. Check MySQL service is running
  2. Verify database credentials in DatabaseManager.java
  3. Check Network: MySQL must be accessible on localhost:3306

### Date format error "Invalid date format"
- **Problem**: Date entered in unsupported format
- **Solution**: Use one of the supported formats listed above

## Features

### ✓ Add Member
- Click location box → **➕ Add Member**
- Enter name and dates (dates optional)
- Dates support word-based format
- Automatically saved to MySQL database

### ✓ Edit Member
- Click location box
- Find member in table
- Click **Edit** button in the Edit column
- Modify any fields
- Changes saved to database

### ✓ Delete Member
- Click location box
- Select member in table
- Click **🗑️ Delete Selected**
- Confirm deletion
- Member removed from database

### ✓ Dynamic Page Creation
- Click the green **+** button to add new pages/sections
- New locations automatically added to database

## Database Schema

### locations table
```
id (INT, Primary Key)
name (VARCHAR, Unique) - Location name
code (VARCHAR, Unique) - Single letter code
```

### members table
```
id (INT, Primary Key)
location_id (INT, Foreign Key) - References locations.id
name (VARCHAR) - Member name
birthdate (VARCHAR) - Word-based date format
baptism_day (VARCHAR) - Word-based date format
membership_date (VARCHAR) - Word-based date format
```

## File Structure

```
Attendance_System/
├── src/attendance_system/
│   ├── Attendance_System.java       (Main application)
│   ├── DatabaseManager.java         (MySQL operations)
│   ├── Member.java                  (Data model)
│   └── SimbalaySectionView.java     (UI for Simbalay)
├── lib/
│   ├── mysql-connector-j-9.6.0.jar  (MySQL JDBC driver)
│   └── sqlite-jdbc-3.44.0.0.jar     (Legacy SQLite driver)
├── build.xml                        (Ant build configuration)
└── nbproject/                       (NetBeans project config)
```

## Next Steps

1. ✓ Set up MySQL database (follow Database Setup section)
2. ✓ Verify database credentials in DatabaseManager.java
3. Open project in NetBeans and build
4. Run the application
5. Add test member to verify database connection
6. Check MySQL Workbench to confirm data was saved

## Support

If you encounter any issues:
1. Check NetBeans console output for error messages
2. Review MySQL error logs
3. Verify MySQL service is running (`Services.msc`)
4. Check firewall settings for port 3306
5. Ensure database credentials are correct

---

**Last Updated**: April 16, 2026
**Database**: MySQL 8.0+
**Java**: Java 25
**IDE**: Apache NetBeans 28
