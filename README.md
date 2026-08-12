# Smart Home System (Spring Boot)

## Requirements

- Java **17+** (JDK, not just a JRE)

## Run

From the project folder:

```powershell
.\mvnw.cmd spring-boot:run
```

Then open:

- `http://localhost:8080/` (login UI)
- `http://localhost:8080/dashboard` (dashboard UI)

## API endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/activity`
- `GET /api/status`
- `GET /health`

## Database

- **Default**: in-memory H2 (no setup required)
- **MySQL (optional)**: start with the `mysql` profile and provide credentials via env vars.

Run with MySQL profile:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Environment variables:

- `DB_USERNAME` (defaults to `root`)
- `DB_PASSWORD` (defaults to empty)

