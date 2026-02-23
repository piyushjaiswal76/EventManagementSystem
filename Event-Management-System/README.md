## Event Management System (Spring Boot, JWT, WebSocket)

This is a **ready-to-run** Spring Boot backend for an Event Management System. It supports:

- **JWT authentication** with Spring Security and **role-based access** (`ADMIN`, `ORGANIZER`, `ATTENDEE`)
- **Event management** (create, update, delete, list, view)
- **Seat reservation system** with row/seat selection and optimistic locking
- **Real-time notifications** using **Spring WebSockets (STOMP)** to push event updates
- **Feedback & ratings** for events
- **Google Calendar integration** via an “Add to Calendar” link
- **Regex-based validation** in a dedicated `validation` package
- **Global exception handling** with custom exceptions
- **H2 in-memory DB** for zero-setup local running

---

### 1. Project Structure (Where each layer lives)

- **Main application**
  - `src/main/java/com/example/Event/Management/System/EventManagementSystemApplication.java`

- **Entities (JPA)**
  - `entity/User.java`
  - `entity/Event.java`
  - `entity/Seat.java`
  - `entity/Reservation.java`
  - `entity/Notification.java`
  - `entity/Feedback.java`

- **Enums**
  - `enums/Role.java`
  - `enums/SeatStatus.java`
  - `enums/EventCategory.java`
  - `enums/NotificationType.java`

- **Repositories**
  - `repository/UserRepository.java`
  - `repository/EventRepository.java`
  - `repository/SeatRepository.java`
  - `repository/ReservationRepository.java`
  - `repository/NotificationRepository.java`
  - `repository/FeedbackRepository.java`

- **DTOs**
  - Auth: `dto/AuthRequest.java`, `dto/RegisterRequest.java`, `dto/AuthResponse.java`
  - Events: `dto/EventCreateRequest.java`, `dto/EventUpdateRequest.java`, `dto/EventResponse.java`
  - Seats/Reservations: `dto/SeatDto.java`, `dto/SeatReservationRequest.java`, `dto/ReservationResponse.java`
  - Feedback: `dto/FeedbackRequest.java`, `dto/FeedbackResponse.java`
  - Notifications: `dto/NotificationRequest.java`, `dto/NotificationDto.java`

- **Validation (Regex in separate folder)**
  - `validation/RegexPatterns.java` (email, password, name, title, location patterns)

- **Security & JWT**
  - `security/JwtService.java`
  - `security/JwtAuthenticationFilter.java`
  - `security/CustomUserDetailsService.java`
  - `security/SecurityConfig.java`

- **Services**
  - Interfaces:
    - `service/AuthService.java`
    - `service/EventService.java`
    - `service/ReservationService.java`
    - `service/FeedbackService.java`
    - `service/NotificationService.java`
  - Implementations:
    - `service/impl/AuthServiceImpl.java`
    - `service/impl/EventServiceImpl.java`
    - `service/impl/ReservationServiceImpl.java`
    - `service/impl/FeedbackServiceImpl.java`
    - `service/impl/NotificationServiceImpl.java`

- **Controllers**
  - `controller/AuthController.java`
  - `controller/EventController.java`
  - `controller/ReservationController.java`
  - `controller/FeedbackController.java`
  - `controller/NotificationController.java`

- **WebSocket Configuration**
  - `config/WebSocketConfig.java`

- **Data Initialization**
  - `config/DataInitializer.java` (creates default ADMIN and ORGANIZER users)

- **Exceptions & Global Handler**
  - `exception/BadRequestException.java`
  - `exception/ResourceNotFoundException.java`
  - `exception/SeatAlreadyReservedException.java`
  - `exception/GlobalExceptionHandler.java`

---

### 2. Dependencies (pom.xml)

`pom.xml` already contains:

- `spring-boot-starter-web`
- `spring-boot-starter-security`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `spring-boot-starter-websocket`
- `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson`
- `com.h2database:h2`
- `org.projectlombok:lombok`
- `spring-boot-starter-test`

You do **not** need to add anything else; just import Maven changes in IntelliJ if prompted.

---

### 3. Configuration (application.properties)

Key configuration in `src/main/resources/application.properties`:

- H2 in-memory DB:
  - URL: `jdbc:h2:mem:eventdb`
  - Console: `/h2-console`
- JPA:
  - `spring.jpa.hibernate.ddl-auto=update` (auto creates/updates tables)
- JWT:
  - `app.security.jwt.secret` (HMAC secret – change for production)
  - `app.security.jwt.expiration-ms=3600000`
- WebSocket:
  - `/ws` STOMP endpoint

---

### 4. How to Run the Project

1. Open a terminal in the project root (`Event-Management-System`).
2. Run:

   ```bash
   mvn spring-boot:run
   ```

3. The app will start on `http://localhost:8080`.
4. Optional: Open H2 console at `http://localhost:8080/h2-console`:
   - JDBC URL: `jdbc:h2:mem:eventdb`
   - User: `sa`
   - Password: *(empty)*

---

### 5. Default Users (for testing roles)

These are created automatically by `DataInitializer` at startup:

- **ADMIN**
  - Email: `admin@ems.com`
  - Password: `Admin@123`
- **ORGANIZER**
  - Email: `organizer@ems.com`
  - Password: `Organizer@123`

You can also register new attendees through the API.

---

### 6. API Endpoints Overview

**Auth (`/api/auth`)**

- `POST /api/auth/register`
  - Registers a new ATTENDEE.
- `POST /api/auth/login`
  - Returns a JWT token.

**Events (`/api/events`)**

- `GET /api/events`
  - Public: list all events.
- `GET /api/events/{id}`
  - Public: get single event.
- `GET /api/events/{id}/google-calendar-link`
  - Public: returns a Google Calendar “Add to Calendar” URL.
- `POST /api/events` (**ORGANIZER/ADMIN**)
  - Create event.
- `PUT /api/events/{id}` (**ORGANIZER/ADMIN**)
  - Update event.
- `DELETE /api/events/{id}` (**ORGANIZER/ADMIN**)
  - Delete event.

**Seat Reservation (`/api/reservations`)**

- `GET /api/reservations/events/{eventId}/seats`
  - Public: list all seats for an event (status AVAILABLE/RESERVED).
- `POST /api/reservations/events/{eventId}` (Authenticated)
  - Reserve a specific seat (row + seatNumber).
- `GET /api/reservations/me` (Authenticated)
  - Get all reservations for the current user.

**Feedback (`/api/feedback`)**

- `POST /api/feedback/events/{eventId}` (Authenticated)
  - Add feedback (rating 1–5 + comment).
- `GET /api/feedback/events/{eventId}`
  - List feedback for an event.

**Notifications (`/api/organizer/notifications`)**

- `POST /api/organizer/notifications/events/{eventId}` (**ORGANIZER/ADMIN**)
  - Create a notification for an event (also broadcasts over WebSocket).
- `GET /api/organizer/notifications/events/{eventId}` (**ORGANIZER/ADMIN**)
  - List notifications for an event.

---

### 7. Real-Time Notifications (Spring WebSocket / STOMP)

- STOMP endpoint: `/ws`
- Clients subscribe to:
  - `/topic/events/{eventId}`
- When an organizer creates a notification with
  - `POST /api/organizer/notifications/events/{eventId}`
  the server:
  - saves it in the DB, and
  - sends a STOMP message to `/topic/events/{eventId}`.

You can test this using any STOMP WebSocket client (e.g. browser with SockJS + Stomp.js).

---

### 8. Google Calendar Integration

For each event, the backend builds a URL like:

- `GET /api/events/{id}/google-calendar-link`
  - Returns a `https://calendar.google.com/calendar/render?action=TEMPLATE&...` link.
  - It encodes:
    - Title
    - Location
    - Start/end time (converted to UTC)

The frontend can redirect the user to this URL so they can add the event to their Google Calendar.

---

### 9. Step-by-Step Postman Testing Guide

#### 9.1. Test Authentication

1. **Login as ADMIN**
   - Method: `POST`
   - URL: `http://localhost:8080/api/auth/login`
   - Body (JSON):
     ```json
     {
       "email": "admin@ems.com",
       "password": "Admin@123"
     }
     ```
   - Copy the `token` from the response (JWT).

2. **(Optional) Register a new attendee**
   - Method: `POST`
   - URL: `http://localhost:8080/api/auth/register`
   - Body:
     ```json
     {
       "fullName": "Test User",
       "email": "testuser@example.com",
       "password": "User@1234"
     }
     ```
   - Copy the `token` if you want to act as that attendee.

#### 9.2. Create an Event (as ORGANIZER)

1. **Login as ORGANIZER to get token**
   - `POST /api/auth/login`
   - Body:
     ```json
     {
       "email": "organizer@ems.com",
       "password": "Organizer@123"
     }
     ```
   - Copy the `token`.

2. **Create event**
   - Method: `POST`
   - URL: `http://localhost:8080/api/events`
   - Headers:
     - `Authorization: Bearer <ORGANIZER_JWT_TOKEN>`
     - `Content-Type: application/json`
   - Body example:
     ```json
     {
       "title": "Spring Boot Conference",
       "location": "Conference Hall A",
       "startDateTime": "2030-01-01T09:00:00",
       "endDateTime": "2030-01-01T17:00:00",
       "category": "CONFERENCE",
       "capacity": 50
     }
     ```
   - Response will contain the event `id` and a `googleCalendarLink`.

#### 9.3. Browse Events (Public)

- `GET http://localhost:8080/api/events`
- `GET http://localhost:8080/api/events/{id}`

No token required.

#### 9.4. View Seats for an Event

- `GET http://localhost:8080/api/reservations/events/{eventId}/seats`
- Response shows each seat with:
  - `rowLabel`, `seatNumber`, `status` (`AVAILABLE` / `RESERVED`)

#### 9.5. Reserve a Seat (as Attendee)

1. **Login as attendee** (if not logged in)
   - `POST /api/auth/login` with attendee credentials.

2. **Reserve**
   - Method: `POST`
   - URL: `http://localhost:8080/api/reservations/events/{eventId}`
   - Headers:
     - `Authorization: Bearer <ATTENDEE_JWT_TOKEN>`
     - `Content-Type: application/json`
   - Body:
     ```json
     {
       "rowLabel": "A",
       "seatNumber": 1
     }
     ```
   - If the seat is already taken, you will get a `409 CONFLICT` with `SeatAlreadyReservedException`.

3. **Check my reservations**
   - `GET http://localhost:8080/api/reservations/me`
   - Headers: `Authorization: Bearer <ATTENDEE_JWT_TOKEN>`

#### 9.6. Add Feedback

1. Method: `POST`
   - URL: `http://localhost:8080/api/feedback/events/{eventId}`
   - Headers:
     - `Authorization: Bearer <ATTENDEE_JWT_TOKEN>`
     - `Content-Type: application/json`
   - Body:
     ```json
     {
       "rating": 5,
       "comment": "Great event!"
     }
     ```

2. Get feedback for event:
   - `GET http://localhost:8080/api/feedback/events/{eventId}`

#### 9.7. Send Real-Time Notification (Organizer)

1. Method: `POST`
   - URL: `http://localhost:8080/api/organizer/notifications/events/{eventId}`
   - Headers:
     - `Authorization: Bearer <ORGANIZER_JWT_TOKEN>`
     - `Content-Type: application/json`
   - Body:
     ```json
     {
       "type": "SCHEDULE_CHANGE",
       "message": "Event start time moved to 10:00 AM."
     }
     ```

2. Any WebSocket client subscribed to `/topic/events/{eventId}` will receive the notification payload in real time.

---

### 10. How Validation & Exceptions Work

- **Validation**
  - DTOs use `@Pattern` with regex constants from `validation/RegexPatterns.java`.
  - Example:
    - Email: `RegexPatterns.EMAIL`
    - Password: `RegexPatterns.PASSWORD`
    - Name, title, location: corresponding regex.

- **Global Exceptions**
  - All controllers are covered by `GlobalExceptionHandler`:
    - `ResourceNotFoundException` → `404 NOT FOUND`
    - `SeatAlreadyReservedException` → `409 CONFLICT`
    - `BadRequestException`, `IllegalArgumentException`, `IllegalStateException` → `400 BAD REQUEST`
    - `AccessDeniedException` → `403 FORBIDDEN`
    - `MethodArgumentNotValidException` → `400 BAD REQUEST` with `fieldErrors`

---

### 11. Summary (What you have ready)

- **Complete layered architecture**: controller, service, repository, entity, DTO, security, validation, exceptions.
- **JWT + role-based access**: ready to test via Postman.
- **Seat reservation + WebSockets + Google Calendar link** implemented.
- **No extra setup** beyond `mvn spring-boot:run` thanks to H2 + starter data.

