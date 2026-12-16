package com.vaygo;

import com.vaygo.config.DBConfig;
import com.vaygo.database.DBConnection;
import com.vaygo.exceptions.BookingException;
import com.vaygo.exceptions.VaygoAuthException;
import com.vaygo.model.Admin;
import com.vaygo.model.BikeRide;
import com.vaygo.model.Booking;
import com.vaygo.model.CarRide;
import com.vaygo.model.Driver;
import com.vaygo.model.Passenger;
import com.vaygo.model.Ride;
import com.vaygo.model.RideMatchResult;
import com.vaygo.model.User;
import com.vaygo.service.AuthService;
import com.vaygo.service.BookingService;
import com.vaygo.service.BookingServiceImpl;
import com.vaygo.service.EcoImpactCalculator;
import com.vaygo.service.FareCalculator;
import com.vaygo.service.RideService;
import com.vaygo.service.RideServiceImpl;
import com.vaygo.ui.VaygoGUI;

import java.awt.GraphicsEnvironment;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Main Entry Point for VAYGO.
 * Boots database, runs auto-setup, and launches Desktop GUI or interactive CLI.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static AuthService authService;
    private static RideService rideService;
    private static BookingService bookingService;
    private static FareCalculator fareCalculator;

    public static void main(String[] args) {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Kolkata"));
        printBanner();

        // 1. Check DB Connectivity
        System.out.println("🔌 Testing MySQL Database connection...");
        boolean connected = DBConnection.testConnection();

        if (connected) {
            System.out.println("✅ Database connection established: " + DBConfig.getUrl());
            DBConnection.initializeDatabaseIfRequired();
        } else {
            System.out.println("⚠️ Could not connect to MySQL server with current credentials in resources/db.properties.");
            System.out.println("   Current User: '" + DBConfig.getUser() + "', URL: " + DBConfig.getUrl());
            System.out.println("   To update credentials, edit 'resources/db.properties' with your MySQL root password.");
        }

        authService = new AuthService();
        rideService = new RideServiceImpl();
        bookingService = new BookingServiceImpl();
        fareCalculator = new FareCalculator();

        // Check if CLI mode requested or if system is running headless
        boolean forceCli = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                forceCli = true;
                break;
            }
        }

        if (forceCli || GraphicsEnvironment.isHeadless()) {
            System.out.println("\n🚀 Launching VAYGO in Console Mode...");
            runCliMenu();
        } else {
            System.out.println("\n🖥️ Launching VAYGO Desktop GUI Application...");
            VaygoGUI.launch();
        }
    }

    private static void printBanner() {
        System.out.println("==========================================================================");
        System.out.println("   🚗 VAYGO - Smart College Ride-Sharing & Carpooling Platform");
        System.out.println("   Tagline: \"Your Route. Your People. Your Ride.\"");
        System.out.println("   Chitkara University | OOP & JDBC DBMS Final Project");
        System.out.println("==========================================================================");
    }

    public static void runCliMenu() {
        while (true) {
            System.out.println("\n----------------- MAIN MENU -----------------");
            System.out.println("1. Quick Login as Aarav Sharma (Driver)");
            System.out.println("2. Quick Login as Rohan Verma (Passenger)");
            System.out.println("3. Quick Login as Campus Admin");
            System.out.println("4. Custom Sign In");
            System.out.println("5. Register New Student Account");
            System.out.println("6. Run Automated OOP & DBMS Feature Demonstration");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        handleUserSession(authService.login("aarav.driver@chitkara.edu.in", "pass123"));
                        break;
                    case "2":
                        handleUserSession(authService.login("rohan.pass@chitkara.edu.in", "pass123"));
                        break;
                    case "3":
                        handleUserSession(authService.login("admin@chitkara.edu.in", "admin123"));
                        break;
                    case "4":
                        handleCustomLogin();
                        break;
                    case "5":
                        handleRegistration();
                        break;
                    case "6":
                        runSelfTestDemonstration();
                        break;
                    case "0":
                        System.out.println("Thank you for using VAYGO! Safe travels.");
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private static void handleCustomLogin() {
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Password: ");
        String pass = scanner.nextLine().trim();

        try {
            User u = authService.login(email, pass);
            handleUserSession(u);
        } catch (VaygoAuthException e) {
            System.out.println("❌ Login Failed: " + e.getMessage());
        }
    }

    private static void handleRegistration() {
        System.out.println("\n--- Student Registration ---");
        System.out.print("Full Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("College Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Password: ");
        String pass = scanner.nextLine().trim();
        System.out.print("Role (PASSENGER / DRIVER): ");
        String role = scanner.nextLine().trim();
        System.out.print("Student Roll ID: ");
        String roll = scanner.nextLine().trim();

        try {
            User u = authService.register(name, email, phone, pass, role, "Chitkara University", roll);
            System.out.println("✅ Registration successful for " + u.getName() + " (" + u.getRole() + ")!");
            handleUserSession(u);
        } catch (VaygoAuthException e) {
            System.out.println("❌ Registration Failed: " + e.getMessage());
        }
    }

    private static void handleUserSession(User user) {
        // Polymorphism demonstration: displayDashboard() called on abstract User reference
        System.out.println("\n--- Session Started ---");
        user.displayDashboard();

        if (user instanceof Driver) {
            driverLoop((Driver) user);
        } else if (user instanceof Passenger) {
            passengerLoop((Passenger) user);
        } else if (user instanceof Admin) {
            adminLoop((Admin) user);
        }
    }

    private static void driverLoop(Driver driver) {
        while (true) {
            System.out.println("\n[Driver Menu - " + driver.getName() + "]");
            System.out.println("1. Publish a New Car Ride");
            System.out.println("2. Publish a New Bike Ride");
            System.out.println("3. View My Published Rides");
            System.out.println("4. View Incoming Booking Requests & Accept");
            System.out.println("5. Mark Ride as Completed (Calculates Eco Savings)");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");

            String c = scanner.nextLine().trim();
            try {
                if ("1".equals(c) || "2".equals(c)) {
                    boolean isBike = "2".equals(c);
                    System.out.print("Source: ");
                    String src = scanner.nextLine().trim();
                    System.out.print("Destination: ");
                    String dst = scanner.nextLine().trim();
                    System.out.print("Via Waypoints (e.g. Zirakpur, Banur): ");
                    String via = scanner.nextLine().trim();
                    System.out.print("Trip Distance in KM: ");
                    double dist = Double.parseDouble(scanner.nextLine().trim());
                    int seats = isBike ? 1 : 3;
                    if (!isBike) {
                        System.out.print("Available Passenger Seats (1-4): ");
                        seats = Integer.parseInt(scanner.nextLine().trim());
                    }

                    double totalCost = fareCalculator.calculateTripCost(dist, isBike ? "BIKE" : "CAR");
                    double costPerSeat = fareCalculator.splitFare(totalCost, seats, isBike ? "BIKE" : "CAR");

                    Ride ride = isBike ? new BikeRide() : new CarRide();
                    ride.setDriverId(driver.getUserId());
                    ride.setVehicleId(isBike ? 2 : 1);
                    ride.setSourceLocation(src);
                    ride.setDestinationLocation(dst);
                    ride.setViaWaypoints(via);
                    ride.setDepartureTime(Timestamp.valueOf(LocalDateTime.now().plusHours(2)));
                    ride.setTotalSeats(seats);
                    ride.setAvailableSeats(seats);
                    ride.setTotalEstimatedCost(totalCost);
                    ride.setCostPerSeat(costPerSeat);
                    ride.setDistanceKm(dist);

                    int rideId = rideService.publishRide(ride);
                    System.out.println("🎉 Published Ride #" + rideId + "! Total: ₹" + totalCost + ", Contribution/seat: ₹" + costPerSeat);
                } else if ("3".equals(c)) {
                    List<Ride> rides = rideService.getRidesByDriver(driver.getUserId());
                    System.out.println("\n--- Your Published Rides (" + rides.size() + ") ---");
                    for (Ride r : rides) {
                        System.out.println("Ride #" + r.getRideId() + " [" + r.getVehicleType() + "] " +
                                r.getSourceLocation() + " -> " + r.getDestinationLocation() +
                                " | Seats: " + r.getAvailableSeats() + "/" + r.getTotalSeats() +
                                " | Fare: ₹" + r.getCostPerSeat() + " | Status: " + r.getStatus());
                    }
                } else if ("4".equals(c)) {
                    List<Booking> reqs = bookingService.getDriverIncomingBookings(driver.getUserId());
                    System.out.println("\n--- Incoming Booking Requests (" + reqs.size() + ") ---");
                    for (Booking b : reqs) {
                        System.out.println("Req #" + b.getBookingId() + " from " + b.getPassengerName() +
                                " (" + b.getSeatsRequested() + " seat) for Ride #" + b.getRideId() +
                                " [" + b.getPickupPoint() + " -> " + b.getDropPoint() + "] Fare: ₹" + b.getFareAmount() +
                                " | Status: " + b.getStatus());
                    }
                    System.out.print("Enter Request ID to Accept (or 0 to skip): ");
                    int bId = Integer.parseInt(scanner.nextLine().trim());
                    if (bId > 0) {
                        bookingService.acceptBooking(bId);
                        System.out.println("✅ Accepted booking #" + bId + "!");
                    }
                } else if ("5".equals(c)) {
                    System.out.print("Enter Ride ID to Complete: ");
                    int rId = Integer.parseInt(scanner.nextLine().trim());
                    rideService.completeRide(rId);
                    System.out.println("🏁 Ride #" + rId + " marked as COMPLETED! Eco savings logged.");
                } else if ("0".equals(c)) {
                    break;
                }
            } catch (Exception e) {
                System.out.println("❌ Action Error: " + e.getMessage());
            }
        }
    }

    private static void passengerLoop(Passenger passenger) {
        while (true) {
            System.out.println("\n[Passenger Menu - " + passenger.getName() + "]");
            System.out.println("1. Smart Search Rides with Route Matching & Compatibility");
            System.out.println("2. View All Available Active Rides");
            System.out.println("3. Book a Seat on a Ride");
            System.out.println("4. View My Bookings");
            System.out.println("5. Cancel a Booking");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");

            String c = scanner.nextLine().trim();
            try {
                if ("1".equals(c)) {
                    System.out.print("Enter Pickup Location: ");
                    String pickup = scanner.nextLine().trim();
                    System.out.print("Enter Destination Location: ");
                    String drop = scanner.nextLine().trim();

                    List<RideMatchResult> matches = rideService.searchRidesSmart(pickup, drop, Timestamp.valueOf(LocalDateTime.now()));
                    System.out.println("\n--- Smart Matched Rides (Ranked by Compatibility) ---");
                    for (RideMatchResult mr : matches) {
                        Ride r = mr.getRide();
                        System.out.printf("[%5.1f%% MATCH] Ride #%d | Driver: %s (Trust: ⭐%.2f) | Route: %s -> %s | Fare: ₹%.0f | %s\n",
                                mr.getCompatibilityScore(), r.getRideId(), r.getDriverName(), r.getDriverTrustScore(),
                                r.getSourceLocation(), r.getDestinationLocation(), r.getCostPerSeat(), mr.getExplanation());
                    }
                } else if ("2".equals(c)) {
                    List<Ride> list = rideService.getAllActiveRides();
                    System.out.println("\n--- All Active Rides (" + list.size() + ") ---");
                    for (Ride r : list) {
                        System.out.println("Ride #" + r.getRideId() + " [" + r.getVehicleType() + "] " +
                                r.getSourceLocation() + " -> " + r.getDestinationLocation() +
                                " | Driver: " + r.getDriverName() + " | Avail Seats: " + r.getAvailableSeats() +
                                " | Fare: ₹" + r.getCostPerSeat());
                    }
                } else if ("3".equals(c)) {
                    System.out.print("Enter Ride ID to book: ");
                    int rId = Integer.parseInt(scanner.nextLine().trim());
                    System.out.print("Pickup point: ");
                    String pick = scanner.nextLine().trim();
                    System.out.print("Drop point: ");
                    String drop = scanner.nextLine().trim();
                    System.out.print("Seats requested: ");
                    int seats = Integer.parseInt(scanner.nextLine().trim());

                    Booking b = bookingService.requestBooking(rId, passenger.getUserId(), seats, pick, drop);
                    System.out.println("🎉 Booking #" + b.getBookingId() + " requested! Total Fare: ₹" + b.getFareAmount() + " (Pending driver approval)");
                } else if ("4".equals(c)) {
                    List<Booking> list = bookingService.getPassengerBookings(passenger.getUserId());
                    System.out.println("\n--- My Bookings (" + list.size() + ") ---");
                    for (Booking b : list) {
                        System.out.println("Booking #" + b.getBookingId() + " [Ride #" + b.getRideId() + "] " +
                                b.getPickupPoint() + " -> " + b.getDropPoint() +
                                " | Seats: " + b.getSeatsRequested() + " | Fare: ₹" + b.getFareAmount() +
                                " | Status: " + b.getStatus());
                    }
                } else if ("5".equals(c)) {
                    System.out.print("Enter Booking ID to cancel: ");
                    int bId = Integer.parseInt(scanner.nextLine().trim());
                    bookingService.cancelBooking(bId);
                    System.out.println("Booking #" + bId + " cancelled.");
                } else if ("0".equals(c)) {
                    break;
                }
            } catch (Exception e) {
                System.out.println("❌ Passenger Error: " + e.getMessage());
            }
        }
    }

    private static void adminLoop(Admin admin) {
        while (true) {
            System.out.println("\n[Campus Admin Menu - " + admin.getName() + "]");
            System.out.println("1. View Platform Summary Statistics & Eco Impact");
            System.out.println("2. List All Registered Users");
            System.out.println("3. Verify Student Account");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");

            String c = scanner.nextLine().trim();
            try {
                if ("1".equals(c)) {
                    System.out.println("\n--- Platform Summary (View v_platform_summary) ---");
                    System.out.println("Campus: Chitkara University");
                    System.out.println("Total CO2 Emissions Saved: " + EcoImpactCalculator.calculateCO2SavedKg(38.0, 3, "CAR") + " kg");
                    System.out.println("Total Fuel Saved: " + EcoImpactCalculator.calculateFuelSavedLiters(38.0, 3, "CAR") + " Liters");
                } else if ("2".equals(c)) {
                    List<User> list = new com.vaygo.dao.UserDAO().getAllUsers();
                    System.out.println("\n--- Platform Users (" + list.size() + ") ---");
                    for (User u : list) {
                        System.out.printf("#%d | %-20s | %-10s | %-30s | Verified: %s | Trust: ⭐%.2f\n",
                                u.getUserId(), u.getName(), u.getRole(), u.getEmail(), (u.isVerified() ? "YES" : "NO"), u.getTrustScore());
                    }
                } else if ("3".equals(c)) {
                    System.out.print("Enter User ID to verify: ");
                    int uId = Integer.parseInt(scanner.nextLine().trim());
                    new com.vaygo.dao.UserDAO().setVerificationStatus(uId, true);
                    System.out.println("✅ User #" + uId + " verified!");
                } else if ("0".equals(c)) {
                    break;
                }
            } catch (Exception e) {
                System.out.println("❌ Admin Error: " + e.getMessage());
            }
        }
    }

    private static void runSelfTestDemonstration() {
        System.out.println("\n=======================================================");
        System.out.println("🧪 RUNNING AUTOMATED VAYGO OOP & DBMS FEATURE DEMO");
        System.out.println("=======================================================");

        // 1. OOP Inheritance & Polymorphism
        System.out.println("\n1. [OOP Polymorphism & Inheritance Demo]");
        User driver = new Driver(2, "Aarav Sharma", "aarav@chitkara.edu.in", "9811122233", "pass", "Chitkara", "2210990001", true, 4.9, 42);
        User passenger = new Passenger(4, "Rohan Verma", "rohan@chitkara.edu.in", "9833344455", "pass", "Chitkara", "2210990003", true, 4.95, 18);
        driver.displayDashboard();
        passenger.displayDashboard();

        // 2. Fare Calculation Polymorphism (Car vs Bike)
        System.out.println("\n2. [Fare Splitting & Polymorphism Demo]");
        Ride car = new CarRide();
        car.setSourceLocation("Rajpura");
        car.setDestinationLocation("Chitkara University");
        car.setTotalEstimatedCost(300.0);
        System.out.println(car.getRideSummary());
        System.out.println("Car split among 3 participants (Driver + 2 pass): ₹" + car.calculateCostPerSeat(3) + "/person");

        Ride bike = new BikeRide();
        bike.setSourceLocation("Zirakpur");
        bike.setDestinationLocation("Chitkara University");
        bike.setTotalEstimatedCost(120.0);
        System.out.println(bike.getRideSummary());
        System.out.println("Bike split between driver & passenger (50-50): ₹" + bike.calculateCostPerSeat(2) + "/person");

        // 3. Smart Route Matching (Feature 5.A & 5.D)
        System.out.println("\n3. [Smart Route Matching & Compatibility Score Demo]");
        Ride longRide = new CarRide();
        longRide.setRideId(101);
        longRide.setSourceLocation("Rajpura");
        longRide.setViaWaypoints("Zirakpur, Banur");
        longRide.setDestinationLocation("Chandigarh");
        longRide.setTotalSeats(3);
        longRide.setAvailableSeats(2);
        longRide.setCostPerSeat(150.0);
        longRide.setDriverName("Aarav");
        longRide.setDriverTrustScore(4.9);
        longRide.setDepartureTime(Timestamp.valueOf(LocalDateTime.now().plusHours(1)));

        List<RideMatchResult> results = com.vaygo.service.RouteMatcher.matchRides(
                List.of(longRide), "Zirakpur", "Chandigarh", Timestamp.valueOf(LocalDateTime.now().plusHours(1))
        );
        for (RideMatchResult res : results) {
            System.out.println("-> Result: " + res);
            System.out.println("   Compatibility: " + res.getCompatibilityScore() + "%");
            System.out.println("   Route Overlap: " + res.getRouteOverlapPercentage() + "%");
            System.out.println("   Explanation: " + res.getExplanation());
        }

        // 4. Eco Impact Tracker (Feature 5.E)
        System.out.println("\n4. [Eco Impact Tracker Demo]");
        double co2 = EcoImpactCalculator.calculateCO2SavedKg(38.0, 3, "CAR");
        double fuel = EcoImpactCalculator.calculateFuelSavedLiters(38.0, 3, "CAR");
        System.out.println("Trip: 38 km carpool with 3 passengers");
        System.out.println("Fuel Saved: " + fuel + " Liters");
        System.out.println("CO2 Emissions Prevented: " + co2 + " kg CO2");

        System.out.println("\n✅ Self-Test Demonstration Complete!");
    }
}
