-- Insert sample vehicles
INSERT INTO vehicles (vehicle_name, brand, model, vehicle_year, is_brand_new, vehicle_type, seating_capacity, 
                       fuel_type, transmission, daily_rate, twelve_hour_rate, twenty_four_hour_rate,
                       driver_per_km_rate, deposit_amount, available, image_url, description, created_at, updated_at)
VALUES 
('Altroze', 'Tata', 'Altroze', 2026, TRUE, 'SEDAN', 5, 'Petrol', 'Manual', 3400.00, 1200.00, 2500.00,
 18.00, 3000.00, TRUE, '/images/tata-altroze.jpg', 'Premium sedan with modern features and excellent fuel efficiency', NOW(), NOW()),
('Punch', 'Tata', 'Punch', 2026, TRUE, 'HATCHBACK', 5, 'Petrol', 'Manual', 3400.00, 1200.00, 2500.00,
 18.00, 3000.00, TRUE, '/images/tata-punch.jpg', 'Brand new compact hatchback with sporty design and advanced tech features', NOW(), NOW()),
('XUV', 'Mahindra', 'XUV700', 2026, TRUE, 'SUV', 7, 'Petrol/Diesel', 'Manual', 3400.00, 1200.00, 2500.00,
 18.00, 3000.00, TRUE, '/images/mahindra-xuv.jpg', 'Feature-rich SUV with premium interiors and advanced safety features', NOW(), NOW()),
('Baleno', 'Suzuki', 'Baleno', 2026, FALSE, 'SEDAN', 5, 'Petrol', 'Manual', 3400.00, 1200.00, 2500.00,
 18.00, 3000.00, TRUE, '/images/suzuki-baleno.jpg', 'Elegant sedan with spacious interiors and efficient engine', NOW(), NOW());

-- Insert admin user
INSERT INTO users (username, email, password, first_name, last_name, role, phone, enabled, created_at)
VALUES ('admin', 'admin@carrental.com', '$2a$10$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.VTtYA/7.J6Ll4a', 
        'Admin', 'User', 'ADMIN', '9999999999', TRUE, NOW());