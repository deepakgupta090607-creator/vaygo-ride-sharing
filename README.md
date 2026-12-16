# VAYGO – Smart College Ride-Sharing & Carpooling Platform

> **Tagline:** *"Your Route. Your People. Your Ride."*  
> **Course / Project:** Object-Oriented Programming (Java) & Database Management Systems (JDBC & MySQL)  
> **Target Institution:** Chitkara University & University Student Communities

---

## 1. Project Overview & Problem Statement

College students commuting from locations like **Rajpura, Patiala, Zirakpur, Chandigarh, and Ambala** to **Chitkara University** frequently face:
- High daily travel and fuel expenses.
- Mismatch between public transport schedules and college class timings.
- Low vehicle occupancy (cars and two-wheelers traveling with empty seats).
- Lack of trust, safety, and verification when looking for daily ride partners.

**VAYGO** solves these issues with a campus-exclusive ride-sharing platform that connects verified students with matching routes, enables fair travel-cost splitting, provides women-safety & SOS emergency tooling, and tracks environmental impact.

---

## 2. Technical Architecture

```text
┌─────────────────────────────────────────────────────────────────┐
│                     VAYGO FRONTEND UI                           │
│   Java Swing + FlatLaf Desktop GUI  /  Interactive Console CLI  │
│   (Login, Driver, Passenger, Admin Dashboards & 3D Route Map)   │
└───────────────────────────────┬─────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────┐
│                  APPLICATION BUSINESS LOGIC LAYER               │
│   • Models (User, Driver, Passenger, Admin, Ride, Car, Bike)    │
│   • Services (AuthService, RideService, BookingService)         │
│   • Algorithms (RouteMatcher, FareCalculator, EcoImpact)        │
│   • Custom Exceptions (BookingException, SeatUnavailableException)│
└───────────────────────────────┬─────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────┐
│                       JDBC DATA ACCESS LAYER                    │
│   • Connection & Schema Bootstrapper (DBConnection.java)        │
│   • PreparedStatements & Row Mappers (DAO Pattern)              │
│   • ACID Transactions with Commit, Rollback & FOR UPDATE Locks  │
└───────────────────────────────┬─────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────┐
│                       MySQL 8.0 DATABASE                        │
│   • 8 Tables: users, vehicles, rides, bookings, payments,       │
│               reviews, complaints, sos_alerts                   │
│   • Views: v_active_rides, v_platform_summary                   │
│   • Stored Procedures: sp_accept_booking, sp_complete_ride      │
│   • Triggers: trg_after_review_insert                           │
└─────────────────────────────────────────────────────────────────┘
```

---

## 3. Java OOP Concepts Demonstrated

| OOP Concept | How VAYGO Implements It in Java | Key Source Files |
| :--- | :--- | :--- |
| **Class & Object** | Real-world domain entities modeled with state and behavior. | [User.java](src/com/vaygo/model/User.java), [Ride.java](src/com/vaygo/model/Ride.java), [Booking.java](src/com/vaygo/model/Booking.java), [Vehicle.java](src/com/vaygo/model/Vehicle.java) |
| **Encapsulation** | `private` fields with validation in setters (e.g., constrained review ratings `1–5`, positive seat counts). | [User.java](src/com/vaygo/model/User.java), [Ride.java](src/com/vaygo/model/Ride.java), [Review.java](src/com/vaygo/model/Review.java) |
| **Inheritance** | `Driver`, `Passenger`, `Admin` extend `User`; `CarRide` & `BikeRide` extend `Ride`; `CashPayment` & `UPIPayment` extend `Payment`. | [Driver.java](src/com/vaygo/model/Driver.java), [Passenger.java](src/com/vaygo/model/Passenger.java), [CarRide.java](src/com/vaygo/model/CarRide.java), [BikeRide.java](src/com/vaygo/model/BikeRide.java) |
| **Polymorphism (Overriding)** | Abstract methods `displayDashboard()` and `calculateCostPerSeat()` behave differently based on runtime object type. | [Driver.java](src/com/vaygo/model/Driver.java), [Passenger.java](src/com/vaygo/model/Passenger.java), [CarRide.java](src/com/vaygo/model/CarRide.java), [BikeRide.java](src/com/vaygo/model/BikeRide.java) |
| **Polymorphism (Overloading)** | Multiple method signatures for ride searching and fare splitting. | [RideDAO.java](src/com/vaygo/dao/RideDAO.java), [FareCalculator.java](src/com/vaygo/service/FareCalculator.java) |
| **Abstraction** | Abstract base classes (`User`, `Ride`, `Payment`) and service interfaces (`RideService`, `BookingService`, `NotificationService`, `FareCalculatable`). | [RideService.java](src/com/vaygo/service/RideService.java), [BookingService.java](src/com/vaygo/service/BookingService.java), [FareCalculatable.java](src/com/vaygo/service/FareCalculatable.java) |
| **Exception Handling** | Custom checked exception hierarchy for domain errors. | [BookingException.java](src/com/vaygo/exceptions/BookingException.java), [SeatUnavailableException.java](src/com/vaygo/exceptions/SeatUnavailableException.java), [RideNotFoundException.java](src/com/vaygo/exceptions/RideNotFoundException.java), [VaygoAuthException.java](src/com/vaygo/exceptions/VaygoAuthException.java) |

---

## 4. DBMS Concepts Demonstrated

1. **Normalized Relational Schema (8 Tables):**
   - `users`, `vehicles`, `rides`, `bookings`, `payments`, `reviews`, `complaints`, and `sos_alerts`.
   - `AUTO_INCREMENT` primary keys and `FOREIGN KEY ... ON DELETE CASCADE` constraints.
   - Performance indexes on routes, departure times, and passenger bookings (`idx_rides_routes`, `idx_rides_departure`, `idx_bookings_user`).
2. **One-to-Many & Many-to-Many Relationships:**
   - One Driver → Many Vehicles (`vehicles.driver_id`).
   - One Driver → Many Rides (`rides.driver_id`).
   - Passengers ↔ Rides linked via `bookings`.
3. **Database Views:**
   - `v_active_rides`: Pre-joined view combining `rides`, `users`, and `vehicles`.
   - `v_platform_summary`: Aggregated platform statistics for the Admin dashboard.
4. **Stored Procedures & Triggers:**
   - `sp_accept_booking`: Atomically checks seat availability, updates booking status, and decrements available seats.
   - `sp_complete_ride`: Finalizes a ride, marks accepted bookings completed, updates driver stats, and calculates $\text{CO}_2$ saved.
   - `trg_after_review_insert`: Automatically recalculates a user's `trust_score` after a new review is inserted.
5. **ACID Transactions & Row Locking:**
   - Implemented in [DBConnection.java](src/com/vaygo/database/DBConnection.java), [BookingDAO.java](src/com/vaygo/dao/BookingDAO.java), and [RideDAO.java](src/com/vaygo/dao/RideDAO.java) using `conn.setAutoCommit(false)`, `SELECT ... FOR UPDATE`, `conn.commit()`, and `conn.rollback()`.

---

## 5. Key Features

1. **Smart Route Matching & Compatibility Score (`0–100%`):**
   - Detects intermediate waypoint overlaps (e.g., `Rajpura -> Zirakpur, Banur -> Chandigarh` matching a passenger searching `Zirakpur -> Chandigarh`) via [RouteMatcher.java](src/com/vaygo/service/RouteMatcher.java).
   - Weighted compatibility score:
     $$\text{Score} = (0.55 \times \text{Route Overlap}) + (0.20 \times \text{Time Match}) + (0.15 \times \text{Driver Trust}) + (0.10 \times \text{Seat Ratio})$$
2. **Dynamic Fare Splitting:**
   - [FareCalculator.java](src/com/vaygo/service/FareCalculator.java) computes trip cost (`₹12/km` for Car, `₹5/km` for Bike) and splits fares across occupants.
3. **Women Safety & Campus SOS Center:**
   - Drivers can flag rides as **Women-Only Safe Rides** (`women_only`).
   - Passengers have an interactive **Live Ride Tracking Map** ([RideMapPanel.java](src/com/vaygo/ui/RideMapPanel.java)) and an **SOS Emergency Center** to save family contacts, dial Police (`112`) / Women Helpline (`1091`), and dispatch live SOS alerts stored in `sos_alerts` for Admin response.
4. **Campus Trust Score & Moderation:**
   - Automatic verification for `@chitkara.edu.in` emails, 1–5 star peer reviews, and Admin dispute/SOS resolution in [AdminDashboardPanel.java](src/com/vaygo/ui/AdminDashboardPanel.java).
5. **Eco Impact Tracker:**
   - [EcoImpactCalculator.java](src/com/vaygo/service/EcoImpactCalculator.java) estimates liters of fuel and kilograms of $\text{CO}_2$ prevented per shared trip.
6. **Modern Desktop GUI + Console CLI Fallback:**
   - Built with Java Swing + FlatLaf ([VaygoGUI.java](src/com/vaygo/ui/VaygoGUI.java)), plus an interactive console mode (`--cli`) with a built-in OOP & DBMS self-test demo.

---

## 6. Project Directory Structure

```text
vaygo-ride-sharing/
├── database/
│   └── vaygo.sql                 # MySQL schema, views, stored procedures, triggers & seed data
├── lib/
│   ├── flatlaf-3.5.4.jar         # FlatLaf modern Swing Look & Feel
│   └── mysql-connector-j.jar     # MySQL 8.x JDBC Driver
├── resources/
│   └── db.properties             # Database connection configuration
├── src/
│   └── com/vaygo/
│       ├── Main.java             # Unified entry point (GUI + CLI mode)
│       ├── config/               # DBConfig.java (loads db.properties)
│       ├── database/             # DBConnection.java (JDBC helpers, ACID transactions, auto-setup)
│       ├── exceptions/           # Custom checked exceptions
│       ├── model/                # Domain models (User, Ride, Booking, Payment, Vehicle, Review, Complaint)
│       ├── dao/                  # Data Access Objects (User, Ride, Booking, Payment, Review, Complaint, Safety, Vehicle)
│       ├── service/              # AuthService, RideService, BookingService, RouteMatcher, FareCalculator, EcoImpactCalculator
│       └── ui/                   # Swing UI (VaygoGUI, LoginPanel, Driver/Passenger/AdminDashboardPanel, RideMapPanel, UIUtils)
├── compile.bat                   # Windows batch script to compile src/ -> bin/
├── setup_database.bat            # Windows batch script to import database/vaygo.sql
├── run_gui.bat                   # Launches the Swing Desktop GUI
├── run_cli.bat                   # Launches the interactive Console CLI (--cli)
└── .gitignore
```

---

## 7. Prerequisites & Setup

### Prerequisites
- **Java JDK 17+** (tested on JDK 26)
- **MySQL Server 8.0+**

### Step 1: Configure Database Credentials
Edit [resources/db.properties](resources/db.properties) so `db.user` and `db.password` match your local MySQL server:

```properties
db.url=jdbc:mysql://localhost:3306/vaygo_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&createDatabaseIfNotExist=true
db.user=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

### Step 2: Import Schema & Seed Data
Run [setup_database.bat](setup_database.bat) (or import manually):

```powershell
mysql -u root -p < database\vaygo.sql
```

*(Note: When MySQL credentials are valid, the app also auto-initializes missing tables/columns on startup via `DBConnection.initializeDatabaseIfRequired()`.)*

### Step 3: Compile
Run [compile.bat](compile.bat) or compile manually:

```powershell
javac -encoding UTF-8 -cp "lib\*" -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
Copy-Item resources\db.properties bin\db.properties -Force
```

### Step 4: Run
- **Desktop GUI:** Run [run_gui.bat](run_gui.bat) or:
  ```powershell
  java -cp "bin;lib\*;resources" com.vaygo.Main
  ```
- **Console CLI:** Run [run_cli.bat](run_cli.bat) or:
  ```powershell
  java -cp "bin;lib\mysql-connector-j.jar;lib\flatlaf-3.5.4.jar;resources" com.vaygo.Main --cli
  ```

---

## 8. Built-in Demo Accounts

| Role | Name | Email | Password | Capabilities |
| :--- | :--- | :--- | :--- | :--- |
| **Driver** | Aarav Sharma | `aarav.driver@chitkara.edu.in` | `pass123` | Publish rides, manage vehicles, accept/reject booking requests, complete rides. |
| **Passenger** | Rohan Verma | `rohan.pass@chitkara.edu.in` | `pass123` | Smart ride search, compatibility %, book seats, live map & SOS, UPI/Cash payment, rate driver. |
| **Admin** | Campus Admin | `admin@chitkara.edu.in` | `admin123` | Platform stats, verify student IDs, manage rides/bookings/complaints, handle SOS alerts, DB browser. |
