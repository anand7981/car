# Car Rental Pre-Booking Application - Development Guide

## Project Overview

This is a Spring Boot 3.2.2 web application for car rental pre-booking with multi-vehicle support, dynamic pricing, and concurrent booking protection.

## Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.2.2 | Application framework |
| Java | 17 | Programming language |
| MySQL | 8.0 | Database |
| JPA/Hibernate | 3.2.x | ORM |
| Thymeleaf | 3.1.x | Template engine |
| Spring Security | 3.2.x | Authentication |
| Lombok | Latest | Boilerplate reduction |
| Maven | 3.9+ | Build tool |

## Architecture

```
car-rental-app/
├── src/main/java/com/carrental/
│   ├── config/           # Configuration classes
│   │   ├── CarRentalApplication.java  # Main entry point
│   │   └── SecurityConfig.java        # Security setup
│   ├── controller/       # Web controllers
│   │   ├── VehicleController.java     # REST API for vehicles
│   │   ├── BookingController.java   # REST API for bookings
│   │   └── WebController.java         # Thymeleaf pages
│   ├── dto/              # Data transfer objects
│   │   ├── VehicleDTO.java
│   │   ├── BookingRequestDTO.java
│   │   └── BookingResponseDTO.java
│   ├── model/            # JPA entities
│   │   ├── Vehicle.java
│   │   ├── Booking.java
│   │   └── User.java
│   ├── repository/       # JPA repositories
│   │   ├── VehicleRepository.java
│   │   ├── BookingRepository.java
│   │   └── UserRepository.java
│   └── service/          # Business logic
│       ├── VehicleService.java
│       ├── BookingService.java
│       └── PricingService.java
├── src/main/resources/
│   ├── application.properties
│   ├── schema.sql, data.sql
│   └── templates/
│       ├── vehicles/list.html
│       ├── vehicles/view.html
│       └── bookings/form.html
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Vehicles (Pre-configured)

1. **Tata Altroze (2026)**
   - Brand: Tata | Type: Sedan | Brand New: Yes | Seats: 5

2. **Tata Punch (2026)**
   - Brand: Tata | Type: Hatchback | Brand New: Yes | Seats: 5

3. **Mahindra XUV (2026)**
   - Brand: Mahindra | Type: SUV | Brand New: Yes | Seats: 7

4. **Suzuki Baleno**
   - Brand: Suzuki | Type: Sedan | Brand New: No | Seats: 5

## Pricing Rules

### Self-Drive Pricing
| Duration | Distance | Rate |
|----------|----------|------|
| 12 hours | 250 km | ₹1,200 |
| 24 hours | 500 km | ₹2,500 |
| Per day | Unlimited | ₹3,400/day |

All prices include toll charges for national highways.

### With Driver Pricing
- **Rate**: ₹18/km
- Includes driver service regardless of distance
- Tolls charged separately

### Security Deposit
- **Amount**: ₹3,000
- **Payment Options**: Cash or Bike (with Owner's RC & Aadhar)
- Required before pickup
- Refundable upon return with full fuel tank

## Key Business Logic

### Concurrent Booking Protection
- Time slots are checked before booking confirmation
- Query checks for overlapping bookings:
  ```sql
  WHERE pickup_datetime < :dropDateTime 
    AND drop_datetime > :pickupDateTime 
    AND booking_status IN ('PENDING', 'CONFIRMED')
  ```
- Prevents double-booking of same time slot

### Booking Validation
- Self-drive minimum: 12 hours
- Vehicle must be available for entire booking period
- Valid datetime formats enforced

### Fuel Policy
- Vehicle provided with full fuel tank
- Customer must return with full fuel tank
- Customer responsible until return

## Development Commands

### Build Project
```bash
mvn clean package
```

### Run Locally
```bash
# With database
mvn spring-boot:run

# Using specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Docker Commands
```bash
# Build and run
docker-compose up -d

# Stop services
docker-compose down

# Rebuild
docker-compose up -d --build
```

### Database
```bash
# View schema
mysql -u root -p car_rental_db

# Reset database
mysql -u root -p < src/main/resources/schema.sql
mysql -u root -p car_rental_db < src/main/resources/data.sql
```

### Testing APIs
```bash
# List vehicles
curl http://localhost:8080/api/vehicles

# Create booking
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"vehicleId":1,"customerName":"John","..."}'
```

## File Naming Conventions

- **Entities**: PascalCase ending in `Entity` (e.g., `Vehicle.java`)
- **DTOs**: PascalCase ending in `DTO` (e.g., `BookingRequestDTO.java`)
- **Repositories**: Interface starting with capitalized name, extending `JpaRepository`
- **Services**: PascalCase ending in `Service`
- **Controllers**: PascalCase ending in `Controller`
- **Constants**: UPPER_SNAKE_CASE

## Code Style

- Use `@Data` from Lombok for getters/setters
- Use `@Builder` for entity creation
- Use `@Valid` for request validation
- Use `@Transactional` at service layer
- Return `ResponseEntity` from controllers

## Common Patterns

### Service Method Template
```java
@Transactional
public ReturnType methodName(Params) {
    // 1. Validate inputs
    // 2. Check business rules
    // 3. Save/update entities
    // 4. Return result
}
```

### Repository Query Pattern
- Use `@Query` for complex queries
- Use method names for simple CRUD
- Always include overlapping booking queries

### REST Controller Pattern
```java
@RestController
@RequestMapping("/api/resource")
public class ResourceController {
    @GetMapping
    public ResponseEntity<List<Resource>> getAll() { ... }
    
    @PostMapping
    public ResponseEntity<Resource> create(@Valid @RequestBody RequestDTO dto) { ... }
}
```

## Error Handling

- Return 404 for not found entities
- Return 400 for validation/business rule failures
- Log exceptions with `@Slf4j`
- Use custom exceptions where appropriate

## Security Notes

- Spring Security is configured but permissive for this demo
- In production: implement full authentication/authorization
- Use HTTPS in production
- Hash passwords with BCrypt

## Deployment

See `DEPLOYMENT_GUIDE.md` for:
- AWS ECS Fargate deployment
- Application Load Balancer setup
- RDS database configuration
- Environment variables

## Frequently Used Paths

| File | Purpose |
|------|---------|
| `src/main/java/com/carrental/service/PricingService.java` | Pricing calculations |
| `src/main/java/com/carrental/service/BookingService.java` | Booking workflow |
| `src/main/java/com/carrental/model/Vehicle.java` | Vehicle entity |
| `src/main/java/com/carrental/model/Booking.java` | Booking entity |
| `src/main/resources/application.properties` | Database config |
| `pom.xml` | Dependencies |

## Next Steps

1. Add admin authentication
2. Implement email notifications
3. Add booking cancellation policy
4. Create admin dashboard
5. Add payment integration
6. Implement review/rating system
