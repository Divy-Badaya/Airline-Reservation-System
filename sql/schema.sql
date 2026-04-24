CREATE DATABASE IF NOT EXISTS airline_reservation;
USE airline_reservation;

-- ----------------------------
-- Drop existing tables (in FK order)
-- ----------------------------
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS seats;
DROP TABLE IF EXISTS flights;
DROP TABLE IF EXISTS users;

-- ----------------------------
-- Table: users
-- ----------------------------
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- Table: flights
-- ----------------------------
CREATE TABLE flights (
    id INT AUTO_INCREMENT PRIMARY KEY,
    airline VARCHAR(100) NOT NULL,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    departure_time DATETIME NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    total_seats INT DEFAULT 36,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------
-- Table: seats
-- ----------------------------
CREATE TABLE seats (
    id INT AUTO_INCREMENT PRIMARY KEY,
    flight_id INT NOT NULL,
    seat_number VARCHAR(5) NOT NULL,
    is_booked BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE CASCADE,
    UNIQUE KEY unique_seat (flight_id, seat_number)
);

-- ----------------------------
-- Table: bookings
-- ----------------------------
CREATE TABLE bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_code VARCHAR(10) UNIQUE NOT NULL,
    user_id INT NOT NULL,
    flight_id INT NOT NULL,
    seat_number VARCHAR(5) NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('CONFIRMED', 'CANCELLED') DEFAULT 'CONFIRMED',
    payment_method VARCHAR(50),
    amount_paid DECIMAL(10,2),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);

-- ----------------------------
-- Seed Data: Admin User
-- ----------------------------
INSERT INTO users (name, email, password, role) VALUES
('Admin', 'admin@airline.com', 'admin123', 'ADMIN');

-- ----------------------------
-- Seed Data: 10 Sample Flights
-- ----------------------------
INSERT INTO flights (id, airline, source, destination, departure_time, price) VALUES
(1,  'Air India',  'Delhi',     'Mumbai',     '2026-05-01 06:00:00', 4500.00),
(2,  'IndiGo',     'Mumbai',    'Bangalore',  '2026-05-01 08:30:00', 3800.00),
(3,  'SpiceJet',   'Delhi',     'Kolkata',    '2026-05-01 10:00:00', 4200.00),
(4,  'Vistara',    'Bangalore', 'Delhi',      '2026-05-02 07:15:00', 5500.00),
(5,  'Air India',  'Chennai',   'Hyderabad',  '2026-05-02 09:00:00', 3200.00),
(6,  'IndiGo',     'Kolkata',   'Mumbai',     '2026-05-02 11:30:00', 4800.00),
(7,  'GoFirst',    'Hyderabad', 'Delhi',      '2026-05-03 06:45:00', 5000.00),
(8,  'SpiceJet',   'Mumbai',    'Chennai',    '2026-05-03 14:00:00', 3600.00),
(9,  'Vistara',    'Delhi',     'Bangalore',  '2026-05-03 16:30:00', 6200.00),
(10, 'Air India',  'Pune',      'Delhi',      '2026-05-04 05:30:00', 5100.00);

-- ----------------------------
-- Seat Generation (36 seats per flight: A1-F6)
-- No stored procedures — plain INSERT statements
-- ----------------------------
INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(1,'A1',0),(1,'A2',0),(1,'A3',0),(1,'A4',0),(1,'A5',0),(1,'A6',0),
(1,'B1',0),(1,'B2',0),(1,'B3',0),(1,'B4',0),(1,'B5',0),(1,'B6',0),
(1,'C1',0),(1,'C2',0),(1,'C3',0),(1,'C4',0),(1,'C5',0),(1,'C6',0),
(1,'D1',0),(1,'D2',0),(1,'D3',0),(1,'D4',0),(1,'D5',0),(1,'D6',0),
(1,'E1',0),(1,'E2',0),(1,'E3',0),(1,'E4',0),(1,'E5',0),(1,'E6',0),
(1,'F1',0),(1,'F2',0),(1,'F3',0),(1,'F4',0),(1,'F5',0),(1,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(2,'A1',0),(2,'A2',0),(2,'A3',0),(2,'A4',0),(2,'A5',0),(2,'A6',0),
(2,'B1',0),(2,'B2',0),(2,'B3',0),(2,'B4',0),(2,'B5',0),(2,'B6',0),
(2,'C1',0),(2,'C2',0),(2,'C3',0),(2,'C4',0),(2,'C5',0),(2,'C6',0),
(2,'D1',0),(2,'D2',0),(2,'D3',0),(2,'D4',0),(2,'D5',0),(2,'D6',0),
(2,'E1',0),(2,'E2',0),(2,'E3',0),(2,'E4',0),(2,'E5',0),(2,'E6',0),
(2,'F1',0),(2,'F2',0),(2,'F3',0),(2,'F4',0),(2,'F5',0),(2,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(3,'A1',0),(3,'A2',0),(3,'A3',0),(3,'A4',0),(3,'A5',0),(3,'A6',0),
(3,'B1',0),(3,'B2',0),(3,'B3',0),(3,'B4',0),(3,'B5',0),(3,'B6',0),
(3,'C1',0),(3,'C2',0),(3,'C3',0),(3,'C4',0),(3,'C5',0),(3,'C6',0),
(3,'D1',0),(3,'D2',0),(3,'D3',0),(3,'D4',0),(3,'D5',0),(3,'D6',0),
(3,'E1',0),(3,'E2',0),(3,'E3',0),(3,'E4',0),(3,'E5',0),(3,'E6',0),
(3,'F1',0),(3,'F2',0),(3,'F3',0),(3,'F4',0),(3,'F5',0),(3,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(4,'A1',0),(4,'A2',0),(4,'A3',0),(4,'A4',0),(4,'A5',0),(4,'A6',0),
(4,'B1',0),(4,'B2',0),(4,'B3',0),(4,'B4',0),(4,'B5',0),(4,'B6',0),
(4,'C1',0),(4,'C2',0),(4,'C3',0),(4,'C4',0),(4,'C5',0),(4,'C6',0),
(4,'D1',0),(4,'D2',0),(4,'D3',0),(4,'D4',0),(4,'D5',0),(4,'D6',0),
(4,'E1',0),(4,'E2',0),(4,'E3',0),(4,'E4',0),(4,'E5',0),(4,'E6',0),
(4,'F1',0),(4,'F2',0),(4,'F3',0),(4,'F4',0),(4,'F5',0),(4,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(5,'A1',0),(5,'A2',0),(5,'A3',0),(5,'A4',0),(5,'A5',0),(5,'A6',0),
(5,'B1',0),(5,'B2',0),(5,'B3',0),(5,'B4',0),(5,'B5',0),(5,'B6',0),
(5,'C1',0),(5,'C2',0),(5,'C3',0),(5,'C4',0),(5,'C5',0),(5,'C6',0),
(5,'D1',0),(5,'D2',0),(5,'D3',0),(5,'D4',0),(5,'D5',0),(5,'D6',0),
(5,'E1',0),(5,'E2',0),(5,'E3',0),(5,'E4',0),(5,'E5',0),(5,'E6',0),
(5,'F1',0),(5,'F2',0),(5,'F3',0),(5,'F4',0),(5,'F5',0),(5,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(6,'A1',0),(6,'A2',0),(6,'A3',0),(6,'A4',0),(6,'A5',0),(6,'A6',0),
(6,'B1',0),(6,'B2',0),(6,'B3',0),(6,'B4',0),(6,'B5',0),(6,'B6',0),
(6,'C1',0),(6,'C2',0),(6,'C3',0),(6,'C4',0),(6,'C5',0),(6,'C6',0),
(6,'D1',0),(6,'D2',0),(6,'D3',0),(6,'D4',0),(6,'D5',0),(6,'D6',0),
(6,'E1',0),(6,'E2',0),(6,'E3',0),(6,'E4',0),(6,'E5',0),(6,'E6',0),
(6,'F1',0),(6,'F2',0),(6,'F3',0),(6,'F4',0),(6,'F5',0),(6,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(7,'A1',0),(7,'A2',0),(7,'A3',0),(7,'A4',0),(7,'A5',0),(7,'A6',0),
(7,'B1',0),(7,'B2',0),(7,'B3',0),(7,'B4',0),(7,'B5',0),(7,'B6',0),
(7,'C1',0),(7,'C2',0),(7,'C3',0),(7,'C4',0),(7,'C5',0),(7,'C6',0),
(7,'D1',0),(7,'D2',0),(7,'D3',0),(7,'D4',0),(7,'D5',0),(7,'D6',0),
(7,'E1',0),(7,'E2',0),(7,'E3',0),(7,'E4',0),(7,'E5',0),(7,'E6',0),
(7,'F1',0),(7,'F2',0),(7,'F3',0),(7,'F4',0),(7,'F5',0),(7,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(8,'A1',0),(8,'A2',0),(8,'A3',0),(8,'A4',0),(8,'A5',0),(8,'A6',0),
(8,'B1',0),(8,'B2',0),(8,'B3',0),(8,'B4',0),(8,'B5',0),(8,'B6',0),
(8,'C1',0),(8,'C2',0),(8,'C3',0),(8,'C4',0),(8,'C5',0),(8,'C6',0),
(8,'D1',0),(8,'D2',0),(8,'D3',0),(8,'D4',0),(8,'D5',0),(8,'D6',0),
(8,'E1',0),(8,'E2',0),(8,'E3',0),(8,'E4',0),(8,'E5',0),(8,'E6',0),
(8,'F1',0),(8,'F2',0),(8,'F3',0),(8,'F4',0),(8,'F5',0),(8,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(9,'A1',0),(9,'A2',0),(9,'A3',0),(9,'A4',0),(9,'A5',0),(9,'A6',0),
(9,'B1',0),(9,'B2',0),(9,'B3',0),(9,'B4',0),(9,'B5',0),(9,'B6',0),
(9,'C1',0),(9,'C2',0),(9,'C3',0),(9,'C4',0),(9,'C5',0),(9,'C6',0),
(9,'D1',0),(9,'D2',0),(9,'D3',0),(9,'D4',0),(9,'D5',0),(9,'D6',0),
(9,'E1',0),(9,'E2',0),(9,'E3',0),(9,'E4',0),(9,'E5',0),(9,'E6',0),
(9,'F1',0),(9,'F2',0),(9,'F3',0),(9,'F4',0),(9,'F5',0),(9,'F6',0);

INSERT INTO seats (flight_id, seat_number, is_booked) VALUES
(10,'A1',0),(10,'A2',0),(10,'A3',0),(10,'A4',0),(10,'A5',0),(10,'A6',0),
(10,'B1',0),(10,'B2',0),(10,'B3',0),(10,'B4',0),(10,'B5',0),(10,'B6',0),
(10,'C1',0),(10,'C2',0),(10,'C3',0),(10,'C4',0),(10,'C5',0),(10,'C6',0),
(10,'D1',0),(10,'D2',0),(10,'D3',0),(10,'D4',0),(10,'D5',0),(10,'D6',0),
(10,'E1',0),(10,'E2',0),(10,'E3',0),(10,'E4',0),(10,'E5',0),(10,'E6',0),
(10,'F1',0),(10,'F2',0),(10,'F3',0),(10,'F4',0),(10,'F5',0),(10,'F6',0);

-- Schema loaded successfully!
SELECT 'Schema loaded successfully!' AS status;
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_flights FROM flights;
SELECT COUNT(*) AS total_seats FROM seats;
