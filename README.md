# URL Shortener Service

A REST API + web dashboard that shortens long URLs, redirects visitors, and tracks click analytics. Built with Spring Boot, Spring Data JPA (Hibernate), Thymeleaf, and MySQL.

## Features
- Generate a unique short URL (Base62-encoded) for any valid long URL
- Redirect from the short URL to the original destination
- Reuses the existing short code if the same URL is submitted twice
- Tracks click counts per short URL
- Analytics dashboard (`/dashboard`) and REST analytics endpoints
- Input validation and clean JSON error responses

## Tech Stack
- Java 17
- Spring Boot 3 (Web, Data JPA, Validation, Thymeleaf)
- Hibernate / MySQL (H2 available for quick local testing)
- Maven

## Project Structure
```
src/main/java/com/codec/urlshortener/
├── model/          # JPA entity: UrlMapping
├── repository/      # Spring Data JPA repository
├── dto/              # Request/response DTOs
├── service/         # Business logic + short-code generation
├── controller/       # REST + redirect + dashboard controllers
├── util/              # Base62 encoder
└── exception/        # Centralized error handling
src/main/resources/templates/analytics.html   # Dashboard UI
```

## Running the App

### Option A — MySQL (default)
1. Create a MySQL server locally (or update the connection string).
2. Edit `src/main/resources/application.properties` with your MySQL username/password if different from `root/root`.
3. Run:
   ```
   mvn spring-boot:run
   ```

### Option B — H2 in-memory (no DB install needed, good for quick demo)
```
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:urlshortenerdb`).

The app starts on `http://localhost:8080`.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/shorten` | Shorten a URL |
| GET | `/{shortCode}` | Redirect to the original URL (increments click count) |
| GET | `/api/analytics/{shortCode}` | Get click stats for one short code |
| GET | `/api/analytics` | Get click stats for all short codes |
| GET | `/dashboard` | Visual analytics dashboard (HTML) |

### Sample request — shorten a URL
```
POST /api/shorten
Content-Type: application/json

{
  "originalUrl": "https://github.com/example/some-very-long-repository-name"
}
```

### Sample response
```json
{
  "originalUrl": "https://github.com/example/some-very-long-repository-name",
  "shortCode": "1",
  "shortUrl": "http://localhost:8080/1"
}
```

Visiting `http://localhost:8080/1` in a browser redirects to the original URL and increments its click count, visible on `/dashboard` or via `/api/analytics/1`.

## Configuration
Change the public base URL used in generated short links via `app.base-url` in `application.properties` (useful when deploying to a real domain).

## Author
Built by Suhas as part of the CodeC Technologies PBL project submission.
