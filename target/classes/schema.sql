-- Database: car_rental_db

CREATE DATABASE IF NOT EXISTS car_rental_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE car_rental_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Vehicles table
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_name VARCHAR(255) NOT NULL,
    brand VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    vehicle_year INT,
    is_brand_new BOOLEAN DEFAULT FALSE,
    vehicle_type VARCHAR(100) NOT NULL,
    seating_capacity INT,
    fuel_type VARCHAR(50),
    transmission VARCHAR(50),
    daily_rate DECIMAL(10,2),
    twelve_hour_rate DECIMAL(10,2),
    twenty_four_hour_rate DECIMAL(10,2),
    driver_per_km_rate DECIMAL(10,2),
    deposit_amount DECIMAL(10,2),
    available BOOLEAN DEFAULT TRUE,
    image_url VARCHAR(500),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_available (available),
    INDEX idx_brand (brand),
    INDEX idx_vehicle_name (vehicle_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bookings table
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    customer_name VARCHAR(255) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    customer_phone VARCHAR(50) NOT NULL,
    booking_type VARCHAR(50),
    pickup_datetime DATETIME NOT NULL,
    drop_datetime DATETIME NOT NULL,
    duration_hours INT,
    total_km INT,
    km_range INT,
    base_price DECIMAL(10,2),
    toll_charges DECIMAL(10,2),
    total_amount DECIMAL(10,2),
    deposit_amount DECIMAL(10,2),
    deposit_type VARCHAR(50),
    owner_rc_number VARCHAR(255),
    owner_aadhar_number VARCHAR(255),
    booking_status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    INDEX idx_customer_email (customer_email),
    INDEX idx_booking_status (booking_status),
    INDEX idx_pickup (pickup_datetime),
    INDEX idx_drop (drop_datetime),
    INDEX idx_vehicle_booking (vehicle_id, pickup_datetime, drop_datetime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create stored procedure to check booking conflicts
DELIMITER $$
CREATE PROCEDURE IF NOT EXISTS check_booking_conflicts(
    IN vehicle_id_param BIGINT,
    IN pickup_param DATETIME,
    IN drop_param DATETIME
)
BEGIN
    SELECT COUNT(*) as conflict_count
    FROM bookings
    WHERE vehicle_id = vehicle_id_param
      AND booking_status IN ('PENDING', 'CONFIRMED')
      AND pickup_datetime < drop_param
      AND drop_datetime > pickup_param;
END$$
DELIMITER ;