# QR-Based Seminar Entry Logger

A Java mini project using **Client–Server–Database** architecture to log seminar attendance.

**Client (Java Swing GUI):** Registers participants and simulates QR scanning.  
**Server (Socket + JDBC):** Handles requests and updates the database.  
**Database (SQLite):** Stores participant and attendance details.

### Requirements
- Java JDK 8 or later  
- `sqlite-jdbc.jar` (add to project libraries)

### How to Run
1. Compile:
```

javac ServerApp.java
javac ClientApp.java

```
2. Run server:
```

java ServerApp

```
3. Run client:
```

java ClientApp

```
4. Register or scan participants using the GUI.

### Database Tables
- `participants(id, name)`  
- `attendance(id, name, timestamp)`  
Data stored in `seminar.db`.

### Features
- Java Swing interface  
- Socket-based communication  
- SQLite database via JDBC  

### Future Work
- Real QR code scanning  
- Admin dashboard for viewing attendance  

**Author:** Saatvika R.  
**Project:** QR-Based Seminar Entry Logger
```

