# Travel Buddy Finder – Spring Boot backend

Java 17+ · Spring Boot 3.5 · Spring Security (JWT) · Spring Data JPA · MySQL · Cloudinary · Lombok

## 1. Run it
1. Install **JDK 17+**, **Maven** and **MySQL 8** (MySQL must be running).
2. Open `src/main/resources/application.properties` and set your MySQL password
   (or set env vars `DB_USERNAME`, `DB_PASSWORD`). The database `travel_buddy_db` and all tables are created automatically.
3. (Optional, for photo uploads) create a free Cloudinary account and set env vars
   `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`
   (or fill the `cloudinary.*` lines in `application.properties`). Without them everything works except image upload, which returns a clear 503 message.
4. Start: `mvn spring-boot:run` (or run `TravelBuddyApplication` from IntelliJ / VS Code). API: `http://localhost:8080/api`.

On the first start an admin and demo data (the 6 trips from the old `trips.js`) are created:

| Account | Email | Password |
|---|---|---|
| Admin | admin@travelbuddy.com | Admin@123 |
| Demo traveller | kiran@example.com | Password@123 |
| Other hosts | ananya@example.com, rahul.mehta@example.com, ... | Password@123 |

Set `SEED_ENABLED=false` to skip the demo data (admin is always created on an empty DB).

## 2. Structure
```
config/      SecurityConfig (JWT, CORS), CloudinaryConfig, DataSeeder
security/    JwtService, JwtAuthFilter, UserPrincipal, SecurityUtil
entity/      User, Trip, JoinRequest, SavedTrip, Notification, Report, BlockedUser, Review (+ enums)
repository/  Spring Data repositories + TripSpecifications (search filters)
dto/         request / response records
mapper/      Entity <-> DTO mappers (UserMapper, TripMapper, ...)
service/     business logic (+ CloudinaryService)
controller/  REST controllers
exception/   ApiException + GlobalExceptionHandler (uniform JSON errors)
```

## 3. API (all under /api, JSON; send `Authorization: Bearer <token>` where marked 🔒)
| Method & path | Purpose |
|---|---|
| POST /auth/register, POST /auth/login | create account / sign in → `{token, user}` |
| GET /auth/me 🔒 | current user |
| GET /trips?q&category&minBudget&maxBudget&startFrom&sort&page&size | Explore (public). sort = recommended, startingSoon, budgetLow, budgetHigh |
| GET /trips/{id} | trip details (public) |
| GET /trips/mine 🔒, GET /trips/joined 🔒 | trips I host / joined |
| POST /trips 🔒 | create – multipart (`data` JSON part + optional `image`) or plain JSON |
| PUT /trips/{id} 🔒, PATCH /trips/{id}/status 🔒, DELETE /trips/{id} 🔒 | edit, publish/draft/cancel, delete (host/admin) |
| POST /trips/{id}/join 🔒 | request to join `{message}` |
| GET /join-requests/incoming 🔒, /mine 🔒 | requests to my trips / my requests |
| PATCH /join-requests/{id}/status 🔒 | host: ACCEPTED / DECLINED / PENDING (capacity is enforced) |
| DELETE /join-requests/{id} 🔒 | traveller cancels / leaves |
| GET/POST/DELETE /saved-trips[/{tripId}] 🔒 | saved trips |
| GET /notifications 🔒, GET /notifications/unread-count 🔒, PATCH /notifications/{id}/read 🔒, POST /notifications/read-all 🔒 | notifications |
| GET/PUT /users/me 🔒, PUT /users/me/password 🔒, POST /users/me/avatar 🔒, POST /users/me/cover 🔒 | profile (+ Cloudinary uploads, multipart part `file`) |
| GET /users/{id}, GET/POST /users/{id}/reviews | public profile, ratings |
| GET /dashboard 🔒 | dashboard numbers |
| POST /reports 🔒, GET /reports/mine 🔒, GET /blocks 🔒, POST/DELETE /blocks/{userId} 🔒 | Safety page |
| GET /admin/stats, GET /admin/reports, PATCH /admin/reports/{id}, GET /admin/users, PATCH /admin/users/{id}/enabled | ADMIN only |

Errors look like `{"status":400,"message":"...","fieldErrors":{...}}`.

## 4. Notes
- `spring.jpa.hibernate.ddl-auto=update` creates/updates tables automatically. Use `validate` + migrations in production.
- Change `app.jwt.secret` (env `JWT_SECRET`, 32+ chars) before deploying.
- CORS allows `http://localhost:5173` (Vite). Add more with env `CORS_ORIGINS`.
# TravelBuddy_Finder_Backend
