# Global Class Offering Booking System

A production-ready Spring Boot backend service for a global live-learning platform that handles online class bookings across different timezones with robust concurrency handling.

## 🎯 Project Overview

This system manages a global class offering booking platform where:
- **Teachers** create course offerings with multiple sessions and manage their schedules
- **Parents/Students** view offerings in their local timezone and book classes
- **System** handles timezone conversions, conflict detection, and concurrent bookings

### Key Features
- ✅ Role-Based Access Control (RBAC) - Teacher & Parent roles
- ✅ JWT-based Authentication with secure token management
- ✅ Timezone conversion for global audiences
- ✅ Concurrency handling with pessimistic locking
- ✅ Booking conflict detection
- ✅ RESTful API with Swagger documentation
- ✅ Modern responsive UI for demo purposes
- ✅ Complete data validation and error handling

## 🛠 Tech Stack

- **Framework**: Spring Boot 4.0.6
- **Language**: Java 21
- **Database**: MySQL 8.0+
- **Authentication**: JWT (JSON Web Tokens)
- **API Documentation**: Swagger/OpenAPI 3.0
- **Frontend**: HTML5, CSS3, Vanilla JavaScript
- **Build Tool**: Maven 3.8+

## 📋 Prerequisites

- Java 21 JDK
- MySQL 8.0 or later
- Maven 3.8+
- Git

## 🚀 Setup Instructions

### 1. Database Setup

```bash
# Create database
mysql -u root -p
CREATE DATABASE class_booking;
USE class_booking;
```

### 2. Clone & Navigate to Project

```bash
cd /path/to/booking
```

### 3. Update Database Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/class_booking
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### 4. Build Project

```bash
mvn clean install
```

### 5. Run Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 6. Access the UI

- **Web UI**: http://localhost:8080
- **Swagger API Docs**: http://localhost:8080/swagger-ui.html

## 📚 API Documentation

### Authentication Endpoints

#### Register User
```
POST /auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "securePassword123",
  "role": "TEACHER",  // or "PARENT"
  "timezone": "America/New_York"
}

Response: {
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "userId": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "TEACHER",
  "timezone": "America/New_York"
}
```

#### Login
```
POST /auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "securePassword123"
}

Response: Same as register
```

### Teacher APIs

#### Create Offering
```
POST /offerings
Authorization: Bearer {token}
Content-Type: application/json

{
  "courseId": 1,
  "teacherId": 1,
  "name": "Saturday Batch",
  "timezone": "America/New_York"
}

Response: {
  "id": 1,
  "courseId": 1,
  "teacherId": 1,
  "name": "Saturday Batch",
  "timezone": "America/New_York"
}
```

#### Add Session to Offering
```
POST /sessions
Authorization: Bearer {token}
Content-Type: application/json

{
  "offeringId": 1,
  "startTime": "2024-06-15T18:00:00Z",
  "endTime": "2024-06-15T19:00:00Z"
}

Response: {
  "id": 1,
  "offeringId": 1,
  "startTime": "2024-06-15T18:00:00Z",
  "endTime": "2024-06-15T19:00:00Z"
}
```

#### Get Teacher's Offerings
```
GET /offerings/teacher/{teacherId}
Authorization: Bearer {token}

Response: [
  {
    "id": 1,
    "courseId": 1,
    "teacherId": 1,
    "name": "Saturday Batch",
    "timezone": "America/New_York"
  }
]
```

### Parent APIs

#### Get Available Offerings (with Timezone Conversion)
```
GET /offerings/available?parentTimezone=Asia/Kolkata&parentId=2
Authorization: Bearer {token}

Response: [
  {
    "id": 1,
    "courseId": 1,
    "teacherId": 1,
    "name": "Saturday Batch",
    "timezone": "America/New_York",
    "isBooked": false,
    "sessions": [
      {
        "id": 1,
        "offeringId": 1,
        "startTime": "2024-06-15T18:00:00Z",
        "endTime": "2024-06-15T19:00:00Z",
        "startTimeInTimezone": "2024-06-16 03:30:00",
        "endTimeInTimezone": "2024-06-16 04:30:00"
      }
    ]
  }
]
```

#### Get Offering Details with Timezone
```
GET /offerings/{offeringId}/details?parentTimezone=Asia/Kolkata&parentId=2
Authorization: Bearer {token}

Response: Same structure as above
```

#### Book Offering
```
POST /bookings
Authorization: Bearer {token}
Content-Type: application/json

{
  "parentId": 2,
  "offeringId": 1
}

Response: {
  "id": 1,
  "parentId": 2,
  "offeringId": 1,
  "bookedAt": "2024-06-10T10:30:00"
}
```

#### Get Parent's Bookings
```
GET /bookings/parent/{parentId}
Authorization: Bearer {token}

Response: [
  {
    "id": 1,
    "parentId": 2,
    "offeringId": 1,
    "bookedAt": "2024-06-10T10:30:00"
  }
]
```

## 🔒 Concurrency Handling

### Problem
Multiple parents booking the same offering simultaneously could lead to conflicting bookings if not handled properly.

### Solution Implemented
1. **Pessimistic Locking**: Database-level row locking prevents concurrent conflicts
2. **Unique Constraint**: Database constraint on `(parentId, offeringId)` prevents duplicate bookings
3. **Transaction Management**: @Transactional ensures atomic operations
4. **Lock Query**: `findByParentIdWithLock()` in BookingRepository uses `@Lock(LockModeType.PESSIMISTIC_WRITE)`

### Code Example
```java
@Transactional
public Booking createBooking(CreateBookingRequest request) {
    // Acquires pessimistic lock on parent's existing bookings
    List<Booking> existingBookings = bookingRepository
        .findByParentIdWithLock(request.getParentId());
    
    // Conflict detection with locked data
    // ... conflict check logic ...
    
    return bookingRepository.save(booking);
}
```

## 🌍 Timezone Handling

### How It Works
1. Teachers create offerings with their local timezone
2. Sessions are stored as UTC `Instant` in database
3. When parents view offerings, sessions are converted to their timezone
4. Conversion happens in real-time using Java's ZoneId

### Supported Timezones
- America/New_York (EST)
- America/Chicago (CST)
- America/Los_Angeles (PST)
- Europe/London (GMT)
- Europe/Paris (CET)
- Asia/Tokyo (JST)
- Asia/Kolkata (IST)
- Australia/Sydney (AEDT)

### Timezone Conversion Example
```
Teacher in New York creates session: 2024-06-15 18:00-19:00 EST
Stored in DB as UTC: 2024-06-15 22:00-23:00Z

Parent in India (IST, UTC+5:30) views:
Displayed as: 2024-06-16 03:30-04:30 IST
```

## ⚠️ Booking Rules & Conflict Detection

### Rule 1: Booking at Offering Level
- Parents book entire offerings, not individual sessions
- One booking covers all sessions in that offering

### Rule 2: Time Conflict Locking
- Once booked, parent cannot book overlapping offerings
- System checks all booked sessions against new sessions
- Prevents double-booking in any timezone

### Rule 3: Concurrent Booking Handling
- Pessimistic locking ensures data consistency
- Simultaneous booking attempts handled safely
- Invalid bookings prevented by database constraints

### Example Conflict Detection
```
Parent books:
- Offering A: June 15, 18:00-19:00 EST

Cannot book:
- Offering B: June 15, 19:00-20:00 EST (overlaps)
- Offering C: June 15, 18:30-19:30 EST (overlaps)

Can book:
- Offering D: June 16, 10:00-11:00 EST (no overlap)
```

## 🔐 Role-Based Access Control

### Teacher
- Create offerings
- Add sessions to offerings
- View own offerings
- Cannot book offerings

### Parent
- View available offerings
- Book offerings (with conflict detection)
- View own bookings
- Cannot create offerings

### Authentication Flow
```
1. User registers with role (TEACHER/PARENT)
2. System generates JWT token
3. Token includes role in claims
4. Controllers verify role via JWT
5. Protected endpoints check user's role
```

## 📊 Database Schema

### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  timezone VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Offerings Table
```sql
CREATE TABLE offerings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  teacher_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  timezone VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (teacher_id) REFERENCES users(id)
);
```

### Sessions Table
```sql
CREATE TABLE sessions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  offering_id BIGINT NOT NULL,
  start_time TIMESTAMP NOT NULL,
  end_time TIMESTAMP NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (offering_id) REFERENCES offerings(id),
  INDEX idx_offering_id (offering_id)
);
```

### Bookings Table
```sql
CREATE TABLE bookings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parent_id BIGINT NOT NULL,
  offering_id BIGINT NOT NULL,
  booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_parent_offering (parent_id, offering_id),
  FOREIGN KEY (parent_id) REFERENCES users(id),
  FOREIGN KEY (offering_id) REFERENCES offerings(id),
  INDEX idx_parent_id (parent_id)
);
```

## 🎬 Demo Workflow

### Teacher Workflow
1. Register as TEACHER with timezone (e.g., America/New_York)
2. Create an offering:
   - Course ID: 1
   - Name: "Python Coding - Saturday Batch"
   - Timezone: America/New_York
3. Add sessions (in UTC):
   - Session 1: 2024-06-15 22:00 - 23:00 UTC (6PM - 7PM EST)
   - Session 2: 2024-06-22 22:00 - 23:00 UTC (6PM - 7PM EST)
4. View offerings dashboard

### Parent Workflow
1. Register as PARENT with timezone (e.g., Asia/Kolkata)
2. View available offerings - sessions auto-convert to IST:
   - Session 1: 2024-06-16 03:30 - 04:30 IST
   - Session 2: 2024-06-23 03:30 - 04:30 IST
3. Click "Book Now" to book the offering
4. System validates no time conflicts
5. Booking confirmed - view in "Your Bookings"
6. Try to book overlapping offering - system rejects with conflict error

## 🧪 Testing Scenarios

### Test 1: Basic Booking
- Create offering with 2 sessions
- Book as parent from different timezone
- Verify timezone conversion
- Verify booking appears in bookings list

### Test 2: Conflict Detection
- Parent books Offering A (Mon 6PM-7PM EST)
- Parent attempts to book Offering B (Mon 6:30PM-7:30PM EST)
- System should reject with conflict error

### Test 3: Concurrent Booking
- Two parents simultaneously book same offering
- Only one should succeed
- Other should get unique constraint violation error

### Test 4: Timezone Conversion
- Teacher creates session at 18:00 EST on June 15
- Verify it displays as 03:30 IST on June 16 for IST parent

## 🐛 Error Handling

The system handles various error scenarios:

```
409 CONFLICT
- Session timing conflict detected
- Already booked this offering
- Unique constraint violation

404 NOT FOUND
- User not found
- Offering not found
- Offering not found or has no sessions

400 BAD REQUEST
- Invalid timezone string
- Missing required fields
- Invalid date format

401 UNAUTHORIZED
- Invalid or missing token
- Token expired

500 INTERNAL SERVER ERROR
- Database errors
- Unexpected server errors
```

## 📝 Assumptions Made

1. **Timezone Validation**: Only valid Java ZoneId timezones accepted
2. **Unique Emails**: Each user must have unique email address
3. **UTC Storage**: All sessions stored as UTC Instant in database
4. **Session Duration**: Sessions can be any duration, no minimum enforced
5. **Offering Immutable**: Once created, offering details cannot be modified (only sessions can be added)
6. **One Booking per Offering**: Parent can only book each offering once
7. **No Cancellation**: System doesn't support cancelling bookings (can be added in future)
8. **Teacher ID**: Parent provides teacher ID when creating offering (no auto-assignment)

## 🔜 Future Enhancements

- [ ] Booking cancellation with refund logic
- [ ] Student notifications via email/SMS
- [ ] Offering capacity limits
- [ ] Pricing and payment integration
- [ ] Student reviews and ratings
- [ ] Recurring sessions creation
- [ ] Admin dashboard for analytics
- [ ] Mobile app
- [ ] Live class integration (Zoom, Meet, etc.)

## 📞 Support

For issues or questions:
1. Check API documentation at `/swagger-ui.html`
2. Review error messages for specific issues
3. Check application logs for server-side errors

## 📄 License

This project is part of the Undo School Backend Engineering Assignment.

---

**Built with ❤️ for Global Education**
