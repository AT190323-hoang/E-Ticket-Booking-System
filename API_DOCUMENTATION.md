# E-Ticket Booking System - API Documentation

## Base URL
```
http://localhost:8083/api/v1
```

## Authentication
All endpoints (except `/auth/*`) require JWT token in the `Authorization` header:
```
Authorization: Bearer <your_jwt_token>
```

---

## 1. Authentication Endpoints

### Register User
```
POST /auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "secure_password",
  "fullName": "John Doe",
  "phone": "+1234567890"
}

Response: 201 Created
{
  "id": 1,
  "email": "user@example.com",
  "fullName": "John Doe",
  "phone": "+1234567890",
  "isActive": true,
  "role": "USER"
}
```

### Login User
```
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "secure_password"
}

Response: 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "phone": "+1234567890",
    "isActive": true,
    "role": "USER"
  }
}
```

### Get User Profile
```
GET /auth/profile/{userId}
Authorization: Bearer <token>

Response: 200 OK
{
  "id": 1,
  "email": "user@example.com",
  "fullName": "John Doe",
  "phone": "+1234567890",
  "isActive": true,
  "role": "USER"
}
```

### Update User Profile
```
PUT /auth/profile/{userId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "Jane Doe",
  "phone": "+1987654321"
}

Response: 200 OK
```

### Delete User Account
```
DELETE /auth/profile/{userId}
Authorization: Bearer <token>

Response: 204 No Content
```

---

## 2. Movie Endpoints

### Get All Active Movies
```
GET /movies
Response: 200 OK
[
  {
    "id": 1,
    "title": "The Shawshank Redemption",
    "description": "Two imprisoned men...",
    "directorName": "Frank Darabont",
    "genre": "Drama",
    "durationMinutes": 142,
    "releaseDate": "1994-10-14T00:00:00",
    "posterUrl": "https://...",
    "rating": 4.9,
    "isActive": true
  }
]
```

### Get Movie by ID
```
GET /movies/{id}
Response: 200 OK
```

### Search Movies by Title
```
GET /movies/search/title?title=Shawshank
Response: 200 OK
```

### Search Movies by Genre
```
GET /movies/search/genre?genre=Drama
Response: 200 OK
```

### Get Top Rated Movies
```
GET /movies/top-rated?minRating=4.0
Response: 200 OK
```

### Create Movie (Admin)
```
POST /movies
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "title": "New Movie",
  "description": "Description...",
  "directorName": "Director Name",
  "genre": "Action",
  "durationMinutes": 120,
  "releaseDate": "2024-12-25T00:00:00",
  "posterUrl": "https://..."
}

Response: 201 Created
```

### Update Movie (Admin)
```
PUT /movies/{id}
Authorization: Bearer <admin_token>
Content-Type: application/json
Response: 200 OK
```

### Delete Movie (Admin)
```
DELETE /movies/{id}
Authorization: Bearer <admin_token>
Response: 204 No Content
```

---

## 3. Theater Endpoints

### Get All Active Theaters
```
GET /theaters
Response: 200 OK
[
  {
    "id": 1,
    "name": "CineMax Downtown",
    "location": "Downtown",
    "city": "New York",
    "totalScreens": 8,
    "phoneNumber": "+1-555-1234",
    "address": "123 Main Street",
    "isActive": true
  }
]
```

### Get Theater by ID
```
GET /theaters/{id}
Response: 200 OK
```

### Get Theaters by City
```
GET /theaters/city/{city}
Response: 200 OK
```

### Search Theaters by Name
```
GET /theaters/search?name=CineMax
Response: 200 OK
```

### Create Theater (Admin)
```
POST /theaters
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "CineMax Downtown",
  "location": "Downtown",
  "city": "New York",
  "totalScreens": 8,
  "phoneNumber": "+1-555-1234",
  "address": "123 Main Street"
}

Response: 201 Created
```

### Update Theater (Admin)
```
PUT /theaters/{id}
Authorization: Bearer <admin_token>
Response: 200 OK
```

### Delete Theater (Admin)
```
DELETE /theaters/{id}
Authorization: Bearer <admin_token>
Response: 204 No Content
```

---

## 4. ShowTime Endpoints

### Get ShowTime by ID
```
GET /showtimes/{id}
Response: 200 OK
```

### Get ShowTimes by Movie
```
GET /showtimes/movie/{movieId}
Response: 200 OK
```

### Get ShowTimes by Theater
```
GET /showtimes/theater/{theaterId}
Response: 200 OK
```

### Get Upcoming ShowTimes
```
GET /showtimes/upcoming/{theaterId}
Response: 200 OK
```

### Get ShowTimes by Date Range
```
GET /showtimes/range?movieId=1&from=2024-12-25T10:00:00&to=2024-12-25T22:00:00
Response: 200 OK
```

### Create ShowTime (Admin)
```
POST /showtimes
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "movie": {"id": 1},
  "theater": {"id": 1},
  "screenNumber": 1,
  "showDateTime": "2024-12-25T19:00:00",
  "ticketPrice": 12.99,
  "totalSeats": 100
}

Response: 201 Created
```

### Update ShowTime (Admin)
```
PUT /showtimes/{id}
Authorization: Bearer <admin_token>
Response: 200 OK
```

### Delete ShowTime (Admin)
```
DELETE /showtimes/{id}
Authorization: Bearer <admin_token>
Response: 204 No Content
```

---

## 5. Booking Endpoints

### Create Booking
```
POST /bookings
Authorization: Bearer <user_token>
Content-Type: application/json

{
  "showTimeId": 1,
  "numberOfSeats": 2,
  "specialRequest": "Wheelchair accessible seats"
}

Response: 201 Created
{
  "bookingReference": "BK1703510400123-a1b2c3d4",
  "totalPrice": 25.98,
  "numberOfSeats": 2,
  "message": "Booking created successfully. Please proceed to payment."
}
```

### Get Booking by ID
```
GET /bookings/{id}
Authorization: Bearer <token>
Response: 200 OK
```

### Get Booking by Reference
```
GET /bookings/reference/{reference}
Authorization: Bearer <token>
Response: 200 OK
```

### Get User Bookings
```
GET /bookings/user/{userId}
Authorization: Bearer <token>
Response: 200 OK
```

### Update Booking Status
```
PUT /bookings/{id}/status?status=CONFIRMED
Authorization: Bearer <token>
Response: 200 OK
```

### Cancel Booking
```
DELETE /bookings/{id}
Authorization: Bearer <token>
Response: 204 No Content
```

---

## 6. Payment Endpoints

### Get Payment by ID
```
GET /payments/{id}
Authorization: Bearer <token>
Response: 200 OK
```

### Get Payment by Booking ID
```
GET /payments/booking/{bookingId}
Authorization: Bearer <token>
Response: 200 OK
```

### Get Payment by Transaction ID
```
GET /payments/transaction/{transactionId}
Authorization: Bearer <token>
Response: 200 OK
```

### Process Payment
```
POST /payments/process
Authorization: Bearer <token>
Content-Type: application/json

{
  "bookingId": 1,
  "paymentMethod": "CREDIT_CARD"
}

Response: 201 Created
{
  "transactionId": "TXN1703510500456-ab12cd",
  "status": "SUCCESS",
  "amount": 25.98,
  "paidAt": "2024-12-25T19:35:00"
}
```

### Refund Payment
```
POST /payments/{paymentId}/refund
Authorization: Bearer <token>
Response: 200 OK
```

---

## 7. Review Endpoints

### Get Review by ID
```
GET /reviews/{id}
Authorization: Bearer <token>
Response: 200 OK
```

### Get Reviews by Movie
```
GET /reviews/movie/{movieId}
Response: 200 OK
```

### Get Reviews by User
```
GET /reviews/user/{userId}
Authorization: Bearer <token>
Response: 200 OK
```

### Get Average Movie Rating
```
GET /reviews/movie/{movieId}/rating
Response: 200 OK
4.5
```

### Create Review
```
POST /reviews
Authorization: Bearer <user_token>
Content-Type: application/json

{
  "movie": {"id": 1},
  "rating": 5,
  "comment": "Excellent movie! Highly recommended."
}

Response: 201 Created
```

### Update Review
```
PUT /reviews/{id}
Authorization: Bearer <user_token>
Content-Type: application/json

{
  "rating": 4,
  "comment": "Good but not as expected"
}

Response: 200 OK
```

### Delete Review
```
DELETE /reviews/{id}
Authorization: Bearer <user_token>
Response: 204 No Content
```

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2024-12-25T19:35:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Not enough available seats. Available: 5"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2024-12-25T19:35:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid credentials"
}
```

### 404 Not Found
```json
{
  "timestamp": "2024-12-25T19:35:00",
  "status": 404,
  "error": "Not Found",
  "message": "Movie not found with id: 999"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2024-12-25T19:35:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

---

## Kafka Events (Async Processing)

### Booking Events
- **booking.created** - Triggers: Email notification, cache update, analytics
- **booking.confirmed** - Triggers: Email confirmation, booking confirmation
- **booking.cancelled** - Triggers: Email cancellation notice, seat release, analytics

### Payment Events
- **payment.initiated** - Payment process started
- **payment.success** - Payment successful, booking confirmed
- **payment.failed** - Payment failed, notification sent

### Review Events
- **review.created** - Movie rating updated, analytics recorded
- **review.updated** - Movie rating recalculated
- **review.deleted** - Movie rating updated

---

## Testing with cURL

```bash
# Register
curl -X POST http://localhost:8083/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@test.com","password":"pass123","fullName":"Test User","phone":"+1234567890"}'

# Login
curl -X POST http://localhost:8083/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@test.com","password":"pass123"}'

# Get all movies
curl -X GET http://localhost:8083/api/v1/movies \
  -H "Authorization: Bearer <your_token>"

# Create booking
curl -X POST http://localhost:8083/api/v1/bookings \
  -H "Authorization: Bearer <your_token>" \
  -H "Content-Type: application/json" \
  -d '{"showTimeId":1,"numberOfSeats":2,"specialRequest":""}'
```

---

## Response Times (with Kafka async processing)
- Movie search: ~50-100ms
- Booking creation: ~110ms (async payment and notifications)
- Payment processing: ~500-1000ms
- Review submission: ~150ms (async rating calculation)

---

## Caching Strategy
- **activeMovies**: 5 minutes TTL
- **movie:{id}**: 10 minutes TTL
- **theater:{id}**: 10 minutes TTL
- **showtime:{id}**: 5 minutes TTL
- **user:{id}**: 15 minutes TTL
- **userEmail:{email}**: 15 minutes TTL
