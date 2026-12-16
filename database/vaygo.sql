-- =====================================================================
-- VAYGO - Smart College Ride-Sharing & Carpooling Platform
-- Tagline: "Your Route. Your People. Your Ride."
-- Database Schema for MySQL 8.0+
-- =====================================================================

CREATE DATABASE IF NOT EXISTS vaygo_db;
USE vaygo_db;

-- Drop tables in proper reverse-foreign-key order
DROP TABLE IF EXISTS sos_alerts;
DROP TABLE IF EXISTS complaints;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS rides;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------
-- 1. USERS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('DRIVER', 'PASSENGER', 'ADMIN') NOT NULL DEFAULT 'PASSENGER',
    college_name VARCHAR(150) DEFAULT 'Chitkara University',
    student_id VARCHAR(50),
    is_verified BOOLEAN DEFAULT FALSE,
    trust_score DECIMAL(3, 2) DEFAULT 5.00,
    total_rides_completed INT DEFAULT 0,
    gender VARCHAR(20) DEFAULT 'OTHER',
    emergency_contact VARCHAR(20) DEFAULT '1091',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- 2. VEHICLES TABLE (One Driver can register multiple vehicles)
-- ---------------------------------------------------------------------
CREATE TABLE vehicles (
    vehicle_id INT AUTO_INCREMENT PRIMARY KEY,
    driver_id INT NOT NULL,
    vehicle_type ENUM('CAR', 'BIKE') NOT NULL,
    model_name VARCHAR(80) NOT NULL,
    license_plate VARCHAR(30) NOT NULL UNIQUE,
    capacity INT NOT NULL, -- e.g., 4 for car, 1 for bike
    fuel_type ENUM('PETROL', 'DIESEL', 'CNG', 'ELECTRIC') DEFAULT 'PETROL',
    color VARCHAR(40),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vehicle_driver FOREIGN KEY (driver_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 3. RIDES TABLE
-- ---------------------------------------------------------------------
CREATE TABLE rides (
    ride_id INT AUTO_INCREMENT PRIMARY KEY,
    driver_id INT NOT NULL,
    vehicle_id INT NOT NULL,
    source_location VARCHAR(120) NOT NULL,
    destination_location VARCHAR(120) NOT NULL,
    via_waypoints VARCHAR(255), -- e.g. "Zirakpur, Banur"
    departure_time DATETIME NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    total_estimated_cost DECIMAL(10, 2) NOT NULL,
    cost_per_seat DECIMAL(10, 2) NOT NULL,
    vehicle_type ENUM('CAR', 'BIKE') NOT NULL,
    status ENUM('SCHEDULED', 'ACTIVE', 'COMPLETED', 'CANCELLED') DEFAULT 'SCHEDULED',
    distance_km DECIMAL(6, 2) DEFAULT 25.0,
    co2_saved_kg DECIMAL(6, 2) DEFAULT 0.0,
    women_only BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ride_driver FOREIGN KEY (driver_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_ride_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 4. BOOKINGS TABLE
-- ---------------------------------------------------------------------
CREATE TABLE bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    ride_id INT NOT NULL,
    passenger_id INT NOT NULL,
    seats_requested INT NOT NULL DEFAULT 1,
    pickup_point VARCHAR(120) NOT NULL,
    drop_point VARCHAR(120) NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'COMPLETED') DEFAULT 'PENDING',
    fare_amount DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_booking_ride FOREIGN KEY (ride_id) REFERENCES rides(ride_id) ON DELETE CASCADE,
    CONSTRAINT fk_booking_passenger FOREIGN KEY (passenger_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 5. PAYMENTS TABLE (Demonstrating Abstraction & Polymorphism)
-- ---------------------------------------------------------------------
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method ENUM('CASH', 'UPI', 'WALLET') NOT NULL,
    payment_status ENUM('PENDING', 'PAID', 'REFUNDED') DEFAULT 'PENDING',
    transaction_ref VARCHAR(100),
    payment_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 6. REVIEWS TABLE (Trust Score and Community Safety)
-- ---------------------------------------------------------------------
CREATE TABLE reviews (
    review_id INT AUTO_INCREMENT PRIMARY KEY,
    ride_id INT NOT NULL,
    reviewer_id INT NOT NULL,
    reviewee_id INT NOT NULL, -- Driver reviewing passenger or Passenger reviewing driver
    rating INT CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_ride FOREIGN KEY (ride_id) REFERENCES rides(ride_id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewee FOREIGN KEY (reviewee_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 7. COMPLAINTS TABLE (Admin Safety and Moderation)
-- ---------------------------------------------------------------------
CREATE TABLE complaints (
    complaint_id INT AUTO_INCREMENT PRIMARY KEY,
    filed_by INT NOT NULL,
    accused_user_id INT NOT NULL,
    ride_id INT,
    subject VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    status ENUM('OPEN', 'IN_INVESTIGATION', 'RESOLVED', 'DISMISSED') DEFAULT 'OPEN',
    admin_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_complaint_filer FOREIGN KEY (filed_by) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_complaint_accused FOREIGN KEY (accused_user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 7B. SOS ALERTS TABLE (Women Safety & Campus Emergency Response)
-- ---------------------------------------------------------------------
CREATE TABLE sos_alerts (
    alert_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    ride_id INT,
    location_text VARCHAR(200) NOT NULL,
    status ENUM('ACTIVE', 'ACKNOWLEDGED', 'RESOLVED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sos_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 8. INDEXES FOR PERFORMANCE
-- ---------------------------------------------------------------------
CREATE INDEX idx_rides_routes ON rides (source_location, destination_location, status);
CREATE INDEX idx_rides_departure ON rides (departure_time);
CREATE INDEX idx_bookings_user ON bookings (passenger_id, status);

-- ---------------------------------------------------------------------
-- 9. VIEWS (DBMS Concepts Demonstration)
-- ---------------------------------------------------------------------

-- View: Active Rides with Driver & Vehicle Details
CREATE OR REPLACE VIEW v_active_rides AS
SELECT 
    r.ride_id,
    r.source_location,
    r.destination_location,
    r.via_waypoints,
    r.departure_time,
    r.total_seats,
    r.available_seats,
    r.cost_per_seat,
    r.vehicle_type,
    r.status AS ride_status,
    u.user_id AS driver_id,
    u.name AS driver_name,
    u.phone AS driver_phone,
    u.trust_score AS driver_trust_score,
    v.model_name AS vehicle_model,
    v.license_plate
FROM rides r
JOIN users u ON r.driver_id = u.user_id
JOIN vehicles v ON r.vehicle_id = v.vehicle_id
WHERE r.status IN ('SCHEDULED', 'ACTIVE');

-- View: Platform Summary Statistics for Admin
CREATE OR REPLACE VIEW v_platform_summary AS
SELECT 
    (SELECT COUNT(*) FROM users WHERE role = 'PASSENGER') AS total_passengers,
    (SELECT COUNT(*) FROM users WHERE role = 'DRIVER') AS total_drivers,
    (SELECT COUNT(*) FROM rides WHERE status = 'COMPLETED') AS total_completed_rides,
    (SELECT COUNT(*) FROM bookings WHERE status = 'ACCEPTED') AS active_bookings,
    (SELECT IFNULL(SUM(fare_amount), 0) FROM bookings WHERE status = 'COMPLETED') AS total_fare_shared,
    (SELECT IFNULL(SUM(co2_saved_kg), 0) FROM rides WHERE status = 'COMPLETED') AS total_co2_saved_kg;

-- ---------------------------------------------------------------------
-- 10. STORED PROCEDURES (DBMS Concepts Demonstration)
-- ---------------------------------------------------------------------

DELIMITER $$

-- Procedure to safely accept a booking and deduct seats in a transaction
CREATE PROCEDURE sp_accept_booking(
    IN p_booking_id INT,
    OUT p_status_code INT, -- 0 = Success, 1 = Not enough seats, 2 = Booking not found
    OUT p_message VARCHAR(100)
)
BEGIN
    DECLARE v_ride_id INT;
    DECLARE v_seats_req INT;
    DECLARE v_avail_seats INT;
    
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_status_code = -1;
        SET p_message = 'Database transaction error';
    END;

    START TRANSACTION;
    
    SELECT ride_id, seats_requested INTO v_ride_id, v_seats_req
    FROM bookings WHERE booking_id = p_booking_id AND status = 'PENDING'
    FOR UPDATE;
    
    IF v_ride_id IS NULL THEN
        SET p_status_code = 2;
        SET p_message = 'Booking not found or not pending';
        ROLLBACK;
    ELSE
        SELECT available_seats INTO v_avail_seats
        FROM rides WHERE ride_id = v_ride_id
        FOR UPDATE;
        
        IF v_avail_seats >= v_seats_req THEN
            UPDATE bookings SET status = 'ACCEPTED' WHERE booking_id = p_booking_id;
            UPDATE rides SET available_seats = available_seats - v_seats_req WHERE ride_id = v_ride_id;
            
            -- Insert or update pending payment
            INSERT INTO payments (booking_id, amount, payment_method, payment_status, transaction_ref)
            SELECT booking_id, fare_amount, 'UPI', 'PENDING', CONCAT('TXN-VAYGO-', booking_id, '-', UNIX_TIMESTAMP())
            FROM bookings WHERE booking_id = p_booking_id;
            
            SET p_status_code = 0;
            SET p_message = 'Booking accepted successfully';
            COMMIT;
        ELSE
            SET p_status_code = 1;
            SET p_message = 'Not enough available seats';
            ROLLBACK;
        END IF;
    END IF;
END$$

-- Procedure to complete a ride and calculate eco savings
CREATE PROCEDURE sp_complete_ride(
    IN p_ride_id INT,
    OUT p_message VARCHAR(100)
)
BEGIN
    DECLARE v_passengers_count INT;
    DECLARE v_distance DECIMAL(6,2);
    DECLARE v_co2_saved DECIMAL(6,2);
    
    START TRANSACTION;
    
    SELECT COUNT(*) INTO v_passengers_count
    FROM bookings WHERE ride_id = p_ride_id AND status = 'ACCEPTED';
    
    SELECT distance_km INTO v_distance FROM rides WHERE ride_id = p_ride_id;
    
    -- Formula: 0.12 kg CO2 per km saved per shared passenger vehicle eliminated
    SET v_co2_saved = v_passengers_count * v_distance * 0.12;
    
    UPDATE rides 
    SET status = 'COMPLETED', co2_saved_kg = v_co2_saved 
    WHERE ride_id = p_ride_id;
    
    UPDATE bookings 
    SET status = 'COMPLETED' 
    WHERE ride_id = p_ride_id AND status = 'ACCEPTED';
    
    -- Update driver total completed rides
    UPDATE users u
    JOIN rides r ON u.user_id = r.driver_id
    SET u.total_rides_completed = u.total_rides_completed + 1
    WHERE r.ride_id = p_ride_id;
    
    COMMIT;
    SET p_message = CONCAT('Ride completed! CO2 saved: ', v_co2_saved, ' kg');
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 11. TRIGGERS (DBMS Concepts Demonstration)
-- ---------------------------------------------------------------------
DELIMITER $$

-- Trigger: Automatically update user trust score when a review is inserted
CREATE TRIGGER trg_after_review_insert
AFTER INSERT ON reviews
FOR EACH ROW
BEGIN
    DECLARE v_avg_rating DECIMAL(3, 2);
    
    SELECT AVG(rating) INTO v_avg_rating
    FROM reviews
    WHERE reviewee_id = NEW.reviewee_id;
    
    UPDATE users
    SET trust_score = ROUND(v_avg_rating, 2)
    WHERE user_id = NEW.reviewee_id;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 12. SEED SAMPLE DATA (Chitkara University & Surrounding Routes)
-- ---------------------------------------------------------------------

-- Users: Admin, Drivers, Passengers
INSERT INTO users (user_id, name, email, phone, password_hash, role, college_name, student_id, is_verified, trust_score, total_rides_completed) VALUES
(1, 'Admin Vaygo', 'admin@chitkara.edu.in', '9876543210', 'admin123', 'ADMIN', 'Chitkara University', 'ADM-001', TRUE, 5.00, 150),
(2, 'Aarav Sharma', 'aarav.driver@chitkara.edu.in', '9811122233', 'pass123', 'DRIVER', 'Chitkara University', '2210990001', TRUE, 4.90, 42),
(3, 'Simran Kaur', 'simran.driver@chitkara.edu.in', '9822233344', 'pass123', 'DRIVER', 'Chitkara University', '2210990002', TRUE, 4.80, 29),
(4, 'Rohan Verma', 'rohan.pass@chitkara.edu.in', '9833344455', 'pass123', 'PASSENGER', 'Chitkara University', '2210990003', TRUE, 4.95, 18),
(5, 'Ishaan Gupta', 'ishaan.pass@chitkara.edu.in', '9844455566', 'pass123', 'PASSENGER', 'Chitkara University', '2210990004', TRUE, 4.70, 12),
(6, 'Mehak Sandhu', 'mehak.pass@chitkara.edu.in', '9855566677', 'pass123', 'PASSENGER', 'Chitkara University', '2210990005', FALSE, 4.50, 4);

-- Vehicles
INSERT INTO vehicles (vehicle_id, driver_id, vehicle_type, model_name, license_plate, capacity, fuel_type, color) VALUES
(1, 2, 'CAR', 'Hyundai i20', 'PB-11-AB-1234', 4, 'PETROL', 'Polar White'),
(2, 3, 'BIKE', 'Royal Enfield Hunter 350', 'PB-70-CD-5678', 1, 'PETROL', 'Dapper Ash');

-- Rides
INSERT INTO rides (ride_id, driver_id, vehicle_id, source_location, destination_location, via_waypoints, departure_time, total_seats, available_seats, total_estimated_cost, cost_per_seat, vehicle_type, status, distance_km, co2_saved_kg) VALUES
(1, 2, 1, 'Rajpura', 'Chitkara University', 'Liberty Chowk, Banur', DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 2 HOUR), 3, 2, 300.00, 100.00, 'CAR', 'SCHEDULED', 18.5, 0.0),
(2, 2, 1, 'Patiala', 'Chitkara University', 'Bahadurgarh, Rajpura', DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 5 HOUR), 3, 3, 450.00, 150.00, 'CAR', 'SCHEDULED', 32.0, 0.0),
(3, 3, 2, 'Zirakpur', 'Chitkara University', 'Banur Toll', DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 3 HOUR), 1, 1, 120.00, 120.00, 'BIKE', 'SCHEDULED', 24.0, 0.0),
(4, 2, 1, 'Sector 17, Chandigarh', 'Chitkara University', 'Zirakpur, Banur', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 1 DAY), 3, 0, 600.00, 200.00, 'CAR', 'COMPLETED', 38.0, 9.12);

-- Bookings
INSERT INTO bookings (booking_id, ride_id, passenger_id, seats_requested, pickup_point, drop_point, status, fare_amount) VALUES
(1, 1, 4, 1, 'Rajpura Bus Stand', 'Chitkara Main Gate', 'ACCEPTED', 100.00),
(2, 1, 5, 1, 'Banur Barrier', 'Chitkara Campus', 'PENDING', 100.00),
(3, 4, 4, 1, 'Zirakpur Flyover', 'Chitkara Main Gate', 'COMPLETED', 200.00),
(4, 4, 5, 1, 'Tribune Chowk', 'Chitkara Main Gate', 'COMPLETED', 200.00),
(5, 4, 6, 1, 'Sector 17 Bus Stand', 'Chitkara Campus', 'COMPLETED', 200.00);

-- Payments
INSERT INTO payments (payment_id, booking_id, amount, payment_method, payment_status, transaction_ref) VALUES
(1, 1, 100.00, 'UPI', 'PENDING', 'TXN-VAYGO-1001'),
(2, 3, 200.00, 'UPI', 'PAID', 'TXN-VAYGO-4001'),
(3, 4, 200.00, 'CASH', 'PAID', 'TXN-VAYGO-4002'),
(4, 5, 200.00, 'UPI', 'PAID', 'TXN-VAYGO-4003');

-- Reviews
INSERT INTO reviews (review_id, ride_id, reviewer_id, reviewee_id, rating, comment) VALUES
(1, 4, 4, 2, 5, 'Very punctual driver, smooth driving and good music!'),
(2, 4, 5, 2, 5, 'Great carpool experience, reached on time for my 9 AM class.');

-- Complaints
INSERT INTO complaints (complaint_id, filed_by, accused_user_id, ride_id, subject, description, status, admin_notes) VALUES
(1, 5, 6, 4, 'Late arrival at pickup point', 'Passenger made everyone wait 10 minutes at Tribune Chowk.', 'RESOLVED', 'Warning sent to passenger regarding punctuality.');
