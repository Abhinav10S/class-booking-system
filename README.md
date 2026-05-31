# Global Class Offering Booking System

A production-ready backend service for a global live-learning platform built with **Java 17** and **Spring Boot 3.3.2**.

---

## Table of Contents

- [Architecture Overview](#architecture-overview)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Key Design Decisions](#key-design-decisions)
- [Getting Started](#getting-started)
- [API Reference](#api-reference)
- [Timezone Handling](#timezone-handling)
- [Concurrency Strategy](#concurrency-strategy)
- [Error Handling](#error-handling)

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│                   HTTP Clients                       │
│         (Teachers, Parents, Admins)                  │
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│              Controllers  (REST Layer)               │
│   TeacherController │ ParentController │ CourseCtrl  │
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│              Services  (Business Logic)              │
│   TeacherService    │ ParentService   │ CourseService│
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│            Repositories  (Data Access)               │
│  TeacherRepo │ ParentRepo │ OfferingRepo │ BookingRepo│
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│                  PostgreSQL                          │
│  teachers │ parents │ courses │ offerings │ sessions │
│                    bookings                          │
└─────────────────────────────────────────────────────┘
```

---

## Tech Stack

| Component        | Technology                    |
|-----------------|-------------------------------|
| Language         | Java 17                       |
| Framework        | Spring Boot 3.3.2             |
| ORM              | Spring Data JPA / Hibernate   |
| Database         | PostgreSQL 15+                |
| API Docs         | SpringDoc OpenAPI (Swagger)   |
| Validation       | Jakarta Bean Validation       |
| Build Tool       | Maven                         |
| Boilerplate      | Lombok                        |

---

## Project Structure

```
src/main/java/com/booking/system/
├── BookingSystemApplication.java       # Entry point
├── config/
│   ├── JacksonConfig.java              # JSON date/time serialization
│   └── OpenApiConfig.java              # Swagger UI configuration
├── controller/
│   ├── CourseController.java
│   ├── ParentController.java
│   └── TeacherController.java
├── dto/
│   ├── request/
│   │   ├── AddSessionRequest.java
│   │   ├── BookOfferingRequest.java
│   │   ├── BulkAddSessionsRequest.java
│   │   ├── CreateCourseRequest.java
│   │   ├── CreateOfferingRequest.java
│   │   ├── CreateParentRequest.java
│   │   └── CreateTeacherRequest.java
│   └── response/
│       ├── ApiResponse.java            # Generic response envelope
│       ├── BookingResponse.java
│       ├── CourseResponse.java
│       ├── OfferingResponse.java
│       ├── ParentResponse.java
│       ├── SessionResponse.java        # Timezone-aware session view
│       └── TeacherResponse.java
├── entity/
│   ├── Booking.java                    # @Version for optimistic locking
│   ├── Course.java
│   ├── Offering.java
│   ├── Parent.java
│   ├── Session.java                    # All times stored in UTC
│   └── Teacher.java
├── enums/
│   ├── BookingStatus.java              # CONFIRMED, CANCELLED
│   └── OfferingStatus.java             # ACTIVE, INACTIVE, COMPLETED
├── exception/
│   ├── BookingConflictException.java
│   ├── DuplicateBookingException.java
│   ├── GlobalExceptionHandler.java     # @RestControllerAdvice
│   ├── InvalidRequestException.java
│   └── ResourceNotFoundException.java
├── repository/
│   ├── BookingRepository.java          # Pessimistic lock query
│   ├── CourseRepository.java
│   ├── OfferingRepository.java
│   ├── ParentRepository.java
│   ├── SessionRepository.java          # Overlap detection queries
│   └── TeacherRepository.java
├── service/
│   ├── CourseService.java
│   ├── ParentService.java
│   ├── TeacherService.java
│   └── impl/
│       ├── CourseServiceImpl.java
│       ├── ParentServiceImpl.java      # Core booking + concurrency logic
│       └── TeacherServiceImpl.java
└── util/
    └── TimezoneUtil.java               # IANA timezone validation
```

---

## Database Design

### Entity-Relationship Diagram

```
courses
  id (PK)
  title
  description
  created_at, updated_at

teachers
  id (PK)
  name
  email (UNIQUE)
  timezone                  ← IANA timezone (e.g. "America/New_York")
  created_at, updated_at

parents
  id (PK)
  name
  email (UNIQUE)
  timezone                  ← IANA timezone (e.g. "Asia/Kolkata")
  created_at, updated_at

offerings
  id (PK)
  title
  description
  course_id (FK → courses)
  teacher_id (FK → teachers)
  max_capacity              ← NULL = unlimited
  status                    ← ACTIVE | INACTIVE | COMPLETED
  created_at, updated_at

sessions
  id (PK)
  offering_id (FK → offerings)
  teacher_id (FK → teachers)
  start_time (UTC Instant)  ← Always stored in UTC
  end_time   (UTC Instant)  ← Always stored in UTC
  created_at, updated_at

  INDEXES: (offering_id), (teacher_id), (start_time, end_time)

bookings
  id (PK)
  parent_id  (FK → parents)
  offering_id (FK → offerings)
  status                    ← CONFIRMED | CANCELLED
  version                   ← Optimistic lock field
  created_at, updated_at

  UNIQUE: (parent_id, offering_id)   ← Prevents duplicate bookings at DB level
  INDEXES: (parent_id), (offering_id), (status)
```

### Why this schema?

- **Sessions reference offering AND teacher** — redundant but avoids joins when listing a teacher's schedule
- **All times in UTC** — single source of truth; converted at read time using viewer's timezone
- **`version` column on Booking** — enables optimistic locking for concurrent updates
- **DB-level UNIQUE on `(parent_id, offering_id)`** — final safety net even if application-level checks are bypassed
- **Indexes on session times** — efficient overlap detection queries

---

## Key Design Decisions

### 1. Booking at Offering Level
Parents book the entire offering (all sessions). This simplifies the data model and matches the business requirement: booking an 8-week course locks all 8 session timeslots.

### 2. Timezone Storage Strategy
- **Storage**: All `start_time` / `end_time` values are stored in UTC (`Instant`)
- **Teacher input**: Teachers pass UTC times (or the client converts)
- **Display**: The `SessionResponse` converts UTC times to the viewer's local timezone at response-building time — no DB timezone conversions needed
- **Conflict detection**: Overlap queries run in UTC — no timezone math in SQL

### 3. Conflict Detection Logic
Two sessions overlap when:
```
A.start < B.end  AND  A.end > B.start
```
This is checked in a single JPQL query across all confirmed bookings for the parent.

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 13+

### 1. Create the Database

```sql
CREATE DATABASE booking_db;
```

### 2. Configure `application.properties`

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/booking_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

### 3. Build and Run

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/booking-system-1.0.0.jar

# OR with Maven
mvn spring-boot:run
```

### 4. Verify

```
Application running at: http://localhost:8080/api
Swagger UI:             http://localhost:8080/api/swagger-ui.html
OpenAPI JSON:           http://localhost:8080/api/v3/api-docs
```

---

## API Reference

### Base URL
```
http://localhost:8080/api/v1
```

### All responses follow this envelope:
```json
{
  "success": true,
  "message": "Success",
  "data": { ... },
  "timestamp": "2025-06-07T10:00:00Z"
}
```

---

### Course APIs

#### `POST /v1/courses` — Create a course
```json
{
  "title": "Minecraft Coding",
  "description": "Learn game design with Minecraft"
}
```

#### `GET /v1/courses` — List all courses

---

### Teacher APIs

#### `POST /v1/teachers/register` — Register a teacher
```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "timezone": "America/New_York"
}
```

#### `POST /v1/teachers/{teacherId}/offerings` — Create an offering
```json
{
  "title": "Saturday Batch",
  "description": "8-week Minecraft Coding course",
  "courseId": 1,
  "maxCapacity": 20
}
```

#### `POST /v1/teachers/{teacherId}/offerings/{offeringId}/sessions` — Add one session
```json
{
  "startTime": "2025-06-07T22:00:00Z",
  "endTime": "2025-06-07T23:00:00Z"
}
```
> For a teacher in `America/New_York` (UTC-4), this displays as 6 PM–7 PM local time.

#### `POST /v1/teachers/{teacherId}/offerings/{offeringId}/sessions/bulk` — Add multiple sessions
```json
{
  "sessions": [
    { "startTime": "2025-06-07T22:00:00Z", "endTime": "2025-06-07T23:00:00Z" },
    { "startTime": "2025-06-14T22:00:00Z", "endTime": "2025-06-14T23:00:00Z" },
    { "startTime": "2025-06-21T22:00:00Z", "endTime": "2025-06-21T23:00:00Z" }
  ]
}
```

#### `GET /v1/teachers/{teacherId}/offerings` — View all offerings + sessions (in teacher's timezone)

---

### Parent APIs

#### `POST /v1/parents/register` — Register a parent
```json
{
  "name": "Bob Smith",
  "email": "bob@example.com",
  "timezone": "Asia/Kolkata"
}
```

#### `GET /v1/parents/{parentId}/offerings` — Browse available offerings
Session times in the response are shown in **Bob's timezone** (`Asia/Kolkata`), regardless of the teacher's timezone.

**Sample response session:**
```json
{
  "startTimeUtc": "2025-06-07T22:00:00Z",
  "endTimeUtc": "2025-06-07T23:00:00Z",
  "startTimeLocal": "2025-06-08T03:30:00+05:30",
  "endTimeLocal": "2025-06-08T04:30:00+05:30",
  "timezone": "Asia/Kolkata"
}
```

#### `POST /v1/parents/{parentId}/bookings` — Book an offering
```json
{
  "offeringId": 1
}
```

**Returns `409 Conflict` if:**
- Already booked this offering
- Any session overlaps with an existing booking
- Offering is at max capacity

#### `GET /v1/parents/{parentId}/bookings` — View all bookings (times in parent's timezone)

---

## Timezone Handling

```
Teacher (America/New_York, UTC-4) creates session:
  → Stores in DB: start_time = "2025-06-07T22:00:00Z"

Parent A (Asia/Kolkata, UTC+5:30) views:
  → Displayed as: "2025-06-08T03:30:00+05:30"

Parent B (Europe/London, UTC+1) views:
  → Displayed as: "2025-06-07T23:00:00+01:00"

Conflict detection runs in UTC — no timezone math needed:
  → "2025-06-07T22:00:00Z" to "2025-06-07T23:00:00Z" overlaps
     "2025-06-07T22:30:00Z" to "2025-06-07T23:30:00Z" ← blocked
```

Valid timezone identifiers: [IANA Time Zone Database](https://en.wikipedia.org/wiki/List_of_tz_database_time_zones)

---

## Concurrency Strategy

The booking endpoint uses a **layered concurrency defense**:

### Layer 1 — Transaction Isolation (`REPEATABLE_READ`)
Prevents a transaction from reading data that another concurrent transaction has changed mid-flight.

### Layer 2 — Pessimistic Write Lock
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT b FROM Booking b WHERE b.parent.id = :parentId AND b.status = 'CONFIRMED'")
List<Booking> findConfirmedBookingsForParentWithLock(Long parentId);
```
When Parent A makes two simultaneous booking requests, the second request **blocks** until the first transaction commits. This ensures conflict detection is always run on the latest committed state.

### Layer 3 — Optimistic Locking (`@Version`)
```java
@Version
private Long version;
```
If two transactions somehow both read the same booking row and both try to update it, the second will receive an `OptimisticLockException` and the client gets a `409 Conflict`.

### Layer 4 — Database UNIQUE Constraint
```sql
UNIQUE (parent_id, offering_id)
```
The absolute last line of defense — even if application logic is bypassed, the DB rejects duplicate bookings.

### Scenario: Two Different Parents Booking the Same Last Spot

```
Parent A ──► [acquire lock on A's bookings] ──► [check capacity: 1 spot left] ──► [insert booking A] ──► [commit]
Parent B ──────────────────────────────────────► [check capacity: 0 spots left] ──► [throw 409]
```
Parent B's capacity check runs after A's transaction commits, so it sees 0 spots.

---

## Error Handling

| HTTP Status | Scenario |
|-------------|----------|
| `400 Bad Request` | Validation failure, invalid timezone, start ≥ end time |
| `404 Not Found` | Teacher / Parent / Offering / Course not found |
| `409 Conflict` | Duplicate booking, time overlap, full capacity, concurrent lock failure |
| `500 Internal Server Error` | Unexpected errors (logged server-side) |

All errors follow the standard `ApiResponse` envelope:
```json
{
  "success": false,
  "message": "Cannot book 'Saturday Batch' — it overlaps with your existing scheduled sessions at: 2025-06-07 22:00:00 UTC – 2025-06-07 23:00:00 UTC.",
  "data": null,
  "timestamp": "2025-06-07T10:05:00Z"
}
```
