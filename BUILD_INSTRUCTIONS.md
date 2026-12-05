# Car Rental Application - Complete Build Instructions

## Project Structure

```
car-rental-app/
├── pom.xml                          # Maven configuration (Spring Boot 3.2.2, Java 17)
├── Dockerfile                       # Multi-stage Docker build
├── docker-compose.yml               # Local development setup
├── README.md                        # Project documentation
├── DEPLOYMENT_GUIDE.md              # AWS ECS deployment guide
├── schema.sql                       # Database schema
├── data.sql                         # Sample data
└── src/
    ├── main/
    │   ├── java/com/carrental/
    │   │   ├── config/
    │   │   │   ├── CarRentalApplication.java  # Main application class
    │   │   │   └── SecurityConfig.java        # Security configuration
    │   │   ├── controller/
    │   │   │   ├── BookingController.java     # REST API for bookings
    │   │   │   ├── VehicleController.java     # REST API for vehicles
    │   │   │   └── WebController.java         # Thymeleaf web controllers
    │   │   ├── dto/
    │   │   │   ├── BookingRequestDTO.java     # Request DTO
    │   │   │   ├── BookingResponseDTO.java    # Response DTO
    │   │   │   └── VehicleDTO.java            # Vehicle data transfer
    │   │   ├── model/
    │   │   │   ├── Booking.java             # Booking entity
    │   │   │   ├── User.java                  # User entity
    │   │   │   └── Vehicle.java               # Vehicle entity
    │   │   ├── repository/
    │   │   │   ├── BookingRepository.java     # JPA repository for bookings
    │   │   │   ├── UserRepository.java        # JPA repository for users
    │   │   │   └── VehicleRepository.java     # JPA repository for vehicles
    │   │   └── service/
    │   │       ├── BookingService.java        # Business logic for bookings
    │   │       ├── PricingService.java        # Dynamic pricing calculations
    │   │       └── VehicleService.java        # Vehicle management
    │   └── resources/
    │       ├── application.properties         # Application configuration
    │       ├── data.sql                       # Sample data
    │       ├── schema.sql                     # Database schema
    │       └── templates/
    │           ├── vehicles/
    │           │   ├── list.html              # Vehicle listing page
    │           │   └── view.html              # Vehicle detail page
    │           └── bookings/
    │               ├── form.html              # Booking form
    │               └── success.html           # Booking confirmation
    └── test/
        └── java/com/carrental/
```

## Build Steps

### Option 1: Local Development (Recommended)

1. **Install Prerequisites**
   ```bash
   # Check Java version (should be 17+)
   java -version
   
   # Check Maven version
   mvn -version
   
   # Check MySQL (if starting manually)
   mysql --version
   ```

2. **Build the Application**
   ```bash
   cd /path/to/car-rental-app
   mvn clean package
   ```

3. **Start MySQL Database**
   ```bash
   # Create database and user
   mysql -u root -p
   
   # Run in MySQL shell:
   CREATE DATABASE car_rental_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'caruser'@'localhost' IDENTIFIED BY 'carpassword';
   GRANT ALL PRIVILEGES ON car_rental_db.* TO 'caruser'@'localhost';
   FLUSH PRIVILEGES;
   EXIT;
   
   # Initialize data
   mysql -u root -p car_rental_db < src/main/resources/data.sql
   ```

4. **Configure application.properties**
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/car_rental_db?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrival=true
   spring.datasource.username=caruser
   spring.datasource.password=carpassword
   ```

5. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

6. **Access the Application**
   - Web Interface: http://localhost:8080
   - API: http://localhost:8080/api/vehicles
   - H2 Console: http://localhost:8080/h2-console (for testing)

### Option 2: Docker Compose (Easy Setup)

1. **Prerequisites**
   - Docker
   - Docker Compose

2. **Build and Start**
   ```bash
   cd /path/to/car-rental-app
   docker-compose up -d
   ```

3. **Access the Application**
   - Web Interface: http://localhost:8080

4. **View Logs**
   ```bash
   docker-compose logs -f app
   ```

5. **Stop Services**
   ```bash
   docker-compose down
   ```

### Option 3: Build Docker Image Manually

1. **Build Image**
   ```bash
   docker build -t car-rental-app:latest .
   ```

2. **Run Container**
   ```bash
   docker run -d -p 8080:8080 \
     -e SPRING_DATASOURCE_URL="jdbc:mysql://host:3306/car_rental_db" \
     -e SPRING_DATASOURCE_USERNAME=user \
     -e SPRING_DATASOURCE_PASSWORD=password \
     car-rental-app:latest
   ```

## Testing the Application

### Test Vehicles API
```bash
# List all vehicles
curl http://localhost:8080/api/vehicles

# Get specific vehicle
curl http://localhost:8080/api/vehicles/1
```

### Test Booking Creation
```bash
# Create a booking (POST)
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "customerName": "John Doe",
    "customerEmail": "john@example.com",
    "customerPhone": "9876543210",
    "bookingType": "SELF_DRIVE",
    "pickupDateTime": "2026-03-15T10:00:00",
    "dropDateTime": "2026-03-15T22:00:00",
    "totalKm": 250,
    "depositType": "CASH"
  }'
```

## Deployment to AWS ECS

See `DEPLOYMENT_GUIDE.md` for step-by-step AWS deployment instructions.

## Default Login Credentials

**Admin Account** (for database management)
- Username: admin
- Password: admin123

## Troubleshooting

### Common Issues

1. **Port 8080 already in use**
   ```bash
   # Kill process using port 8080
   lsof -ti:8080 | xargs kill -9  # Linux/Mac
   # or on Windows:
   netstat -ano | findstr :8080
   taskkill /F /PID <process_id>
   ```

2. **Database connection failed**
   - Check MySQL is running
   - Verify credentials in application.properties
   - Check firewall rules

3. **Docker build succeeds but app fails**
   - Check environment variables are set
   - Verify database is accessible from container

### Logs

- Application logs: `mvn spring-boot:run` shows console output
- Docker logs: `docker-compose logs -f app`
