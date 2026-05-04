# Attendance System - Complete Setup Guide

## Project Overview
The Attendance System is a JavaFX desktop application for managing attendance across multiple events and locations, with a database backend for member information.

## Architecture Overview

### File Structure
```
src/attendance_system/
├── Attendance_System.java       # Main application class (Navigation & UI orchestration)
├── DatabaseManager.java          # Database operations (SQLite)
├── Member.java                   # Member model class
└── SimbalaySectionView.java      # Simbalay section UI with member table
```

### Key Features

#### 1. **Multi-Page Navigation System**
   - **Simbalay** - Location-based attendance with member database
   - **Bible Study** - Bible study attendance tracking
   - **Discipleship** - Discipleship program tracking
   - **Prayer Meeting** - Prayer meeting attendance tracking
   - **+ Button** - Add new custom event pages dynamically

#### 2. **Simbalay Section Features**
   - **6 Location Boxes** with color-coded backgrounds:
     - Ruparan (R) - Blue
     - San Agustin (S) - Red
     - Dawis (D) - Orange
     - Aplaya (A) - Purple
     - Odaca (O) - Teal
     - Plus button for adding new locations
   
   - **Member Table** for each location with columns:
     - Member Name
     - Birthdate (YYYY-MM-DD)
     - Baptism Day (YYYY-MM-DD)
     - Membership Date (YYYY-MM-DD)
   
   - **Operations**:
     - Add new members
     - Delete existing members
     - View all members for a location

#### 3. **Database Structure**
   - **SQLite Database**: `attendance_system.db`
   - **Tables**:
     - `locations`: Stores location/event names and codes
     - `members`: Stores member information linked to locations

### Class Responsibilities

#### `Attendance_System.java`
- Main application entry point
- Manages navigation between pages
- Creates and updates the navigation bar
- Delegates view creation to specialized view classes

#### `DatabaseManager.java`
- Initializes SQLite database and tables
- Handles all CRUD operations for locations and members
- Manages database connections
- Methods:
  - `addMember()` - Add new member
  - `getMembersByLocation()` - Retrieve members for a location
  - `updateMember()` - Update member information
  - `deleteMember()` - Remove member from database
  - `addLocation()` - Add new location/event

#### `Member.java`
- Data model for member information
- Properties: id, name, birthdate, baptismDay, membershipDate
- Getters and setters for all properties

#### `SimbalaySectionView.java`
- Creates the UI for the Simbalay section
- Manages location boxes and member table
- Handles user interactions:
  - Opening member tables for each location
  - Adding new members
  - Deleting members
- Uses JavaFX TableView for member list

## Dependencies
- **JavaFX** (included with NetBeans)
- **SQLite JDBC Driver** (sqlite-jdbc-3.44.0.0.jar) - Located in `lib/` folder

## How to Compile and Run

### Option 1: Using NetBeans IDE
1. Open the project in NetBeans
2. Right-click on the project → "Clean and Build"
3. Right-click on the project → "Run"

### Option 2: Using Terminal (if Java/Ant are in PATH)
```bash
cd "c:\Users\PC\Documents\NetBeansProjects\Attendance_System"
ant clean build
ant run
```

## Usage Guide

### Navigating Pages
- Click on the top navigation bar to switch between pages
- Click the green **+** button to add a new page

### Using Simbalay
1. Click on any location box to open the member table
2. Use the "Add Member" button to add new members
3. Fill in member details:
   - Name (required)
   - Birthdate (optional, format: YYYY-MM-DD)
   - Baptism Day (optional, format: YYYY-MM-DD)
   - Membership Date (optional, format: YYYY-MM-DD)
4. Select a member and click "Delete Selected" to remove them
5. Click the **+** box to add new locations to Simbalay

### Database
- Database file is automatically created at: `attendance_system.db`
- All member data persists between application runs
- Default locations are auto-created on first run

## Future Enhancements
- Add attendance marking for dates
- Export attendance reports to PDF/Excel
- Edit existing members
- Search and filter members
- Bulk import members from file
- Attendance statistics and analytics
- User authentication
- Multi-user support
