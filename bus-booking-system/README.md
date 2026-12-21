# Bus Booking System — Spring Boot Backend

## Structure
```
bus-booking-system/
├── backend/                  Spring Boot project (Maven)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/busbooking/...
│       └── resources/application.properties
└── database/
    └── schema.sql            MySQL schema + default admin user
```

## Setup

1. **Create the database**
   ```bash
   mysql -u root -p < database/schema.sql
   ```

2. **Configure `backend/src/main/resources/application.properties`**
   - `spring.datasource.password` → your MySQL password
   - `spring.mail.username` / `spring.mail.password` → a Gmail address + an
     [App Password](https://myaccount.google.com/apppasswords) (not your normal Gmail password)

3. **Run**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   The API will start on `http://localhost:8080`.

## Default admin login
- Email: `admin@busbooking.com`
- Password: `admin123`

## Notes
- `PaymentRepository.java` was referenced by `PaymentService` in your code but wasn't
  included in what you sent — I added it following the same pattern as the other
  repositories so the project compiles.
- The `service/AdminService.java` and `dto/*` other than the 4 listed were not used by
  any controller, so nothing extra was added there.
- `OtpService.generateAndSendOtp` currently returns the OTP directly (useful for testing).
  Remove that before going to production — it should only be emailed/texted, not returned
  in the API response.
- SMS OTP delivery is stubbed — integrate Twilio/MSG91 in `OtpService` where noted.
