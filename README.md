# 🚗 Car Rental Pre-Booking Application

A complete Spring Boot web application for car rental pre-booking with multi-vehicle support, dynamic pricing, and concurrent booking protection.

## Technology Stack

| Technology | Version |
|------------|---------|
| Spring Boot | 3.2.2 |
| Java | 17 |
| MySQL | 8.0 |
| JPA/Hibernate | 3.2.x |
| Thymeleaf | 3.1.x |
| Spring Security | 3.2.x |
| Maven | 3.9.x |
| Docker | Latest |

## Features

### Vehicle Management
- Add/Edit/Delete vehicles
- Filter by brand, type, availability
- Track vehicle status (available/unavailable)

### Booking System
- **Concurrent Booking Protection**: Prevents double-booking of time slots
- **Dynamic Pricing**: Automatic calculation based on booking type and duration
- **Real-time Availability Check**: Instant validation of available slots

### Pricing Types (Self-Drive)

| Duration | KM Range | Price |
|----------|----------|-------|
| 12 hours | 250 km | ₹1,200 |
| 24 hours | 500 km | ₹2,500 |
| Per day | Unlimited | ₹3,400/day |

All prices include toll charges for national highways.

### Pricing Types (With Driver)

- **Per km rate**: ₹18/km
- Includes driver service regardless of distance
- Tolls charged separately

### Security Deposit
- **Amount**: ₹3,000
- **Payment Options**: Cash or Bike (with Owner's RC & Aadhar)
- Required before pickup

## Vehicles Available

1. **Tata Altroze (2026)**
   - Brand: Tata
   - Type: Sedan
   - Brand New: Yes
   - Seating: 5

2. **Tata Punch (2026)**
   - Brand: Tata
   - Type: Hatchback
   - Brand New: Yes
   - Seating: 5

3. **Mahindra XUV (2026)**
   - Brand: Mahindra
   - Type: SUV
   - Brand New: Yes
   - Seating: 7

4. **Suzuki Baleno**
   - Brand: Suzuki
   - Type: Sedan
   - Brand New: No
   - Seating: 5

## Prerequisites

1. **Java 17 JDK** - [Download](https://adoptium.net/temurin/releases/?version=17)
2. **MySQL 8.0** - [Download](https://dev.mysql.com/downloads/mysql/)
3. **Maven 3.9+** - [Download](https://maven.apache.org/download.cgi)
4. **Docker** (for containerization) - [Download](https://www.docker.com/)

## Installation

### Local Development Setup

1. **Clone the repository**
```bash
git clone [repository-url]
cd car-rental-app
```

2. **Configure MySQL**
```bash
# Create database and user
mysql -u root -p
CREATE DATABASE car_rental_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'caruser'@'localhost' IDENTIFIED BY 'carpassword';
GRANT ALL PRIVILEGES ON car_rental_db.* TO 'caruser'@'localhost';
FLUSH PRIVILEGES;
```

3. **Configure application.properties**
Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/car_rental_db?useSSL=false&serverTimezone=Asia/Kolkata
spring.datasource.username=caruser
spring.datasource.password=carpassword
```

4. **Build the application**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

6. **Access the application**
Open: http://localhost:8080

### Database Schema

The application auto-creates tables using JPA. For manual schema creation:

```bash
mysql -u root -p car_rental_db < src/main/resources/schema.sql
```

### Docker Setup

1. **Build and run with Docker Compose**
```bash
docker-compose up -d
```

2. **Or build and run manually**
```bash
# Build image
docker build -t car-rental-app .

# Run container
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host:3306/car_rental_db \
  -e SPRING_DATASOURCE_USERNAME=user \
  -e SPRING_DATASOURCE_PASSWORD=password \
  car-rental-app
```

## API Endpoints

### Vehicle APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/vehicles | List all vehicles |
| GET | /api/vehicles/{id} | Get vehicle by ID |
| GET | /api/vehicles/search?q=keyword | Search vehicles |
| POST | /api/vehicles | Create vehicle (Admin) |
| PUT | /api/vehicles/{id} | Update vehicle (Admin) |
| DELETE | /api/vehicles/{id} | Delete vehicle (Admin) |

### Booking APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/bookings | Create new booking |
| GET | /api/bookings/{id} | Get booking by ID |
| GET | /api/bookings/user/{email} | Get user's bookings |
| GET | /api/bookings/status/{status} | Get bookings by status |
| POST | /api/bookings/{id}/confirm | Confirm booking |
| POST | /api/bookings/{id}/cancel | Cancel booking |
| GET | /api/bookings/check-availability | Check slot availability |

### Web Interface
| URL | Description |
|-----|-------------|
| / | Home page with vehicle listing |
| /vehicles | Browse vehicles |
| /vehicles/{id} | View vehicle details |
| /booking/new?vehicleId={id} | Book a vehicle |
| /bookings | View my bookings |

## Database Structure

### Tables

1. **users**: Customer and admin accounts
2. **vehicles**: Vehicle catalog with pricing
3. **bookings**: Booking records with status tracking

### Relationships

- Bookings belong to one Vehicle
- Bookings belong to one User (via email)

## Business Rules

### Booking Validation
- Self-drive minimum duration: 12 hours
- Time slots not available for double booking
- Vehicle must be available for entire booking period

### Pricing Rules
- Self-drive: Based on duration (12h/24h/per-day rates)
- With driver: Fixed per km rate (₹18/km)
- Toll charges: ₹5/km for national highways

### Deposit Rules
- ₹3,000 security deposit required
- Payment: Cash or Bike with documents
- Refundable upon return with full fuel tank

### Return Conditions
- Vehicle provided with full fuel tank
- Customer responsible until return
- Must return with full fuel tank

## Testing

### Run Tests
```bash
mvn test
```

### Test Coverage
- Entity repositories
- Service layer
- Booking pricing logic
- Concurrent booking scenarios

## Deployment

### AWS ECS Fargate (Free Tier)

See [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) for detailed instructions.

### Environment Variables
| Variable | Required | Default |
|----------|----------|---------|
| SPRING_DATASOURCE_URL | Yes | - |
| SPRING_DATASOURCE_USERNAME | Yes | - |
| SPRING_DATASOURCE_PASSWORD | Yes | - |

## Default Credentials

**Admin Account** (for database management)
- Username: admin
- Password: admin123

## Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Email: support@carrental.com
- Phone: 1800-CAR-RENTAL
