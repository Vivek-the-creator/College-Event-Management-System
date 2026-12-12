# CampusConnect Spring Boot Backend

Spring Boot microservice for **CampusConnect** handling transactional ticket bookings, funding contributions, campus points & notifications, scheduled event completion, and platform analytics over the shared PostgreSQL database.

## Prerequisites

- **Java 17+** (JDK)
- **Maven 3.9+** (or open `backend/pom.xml` in IntelliJ IDEA / VS Code Java Extension Pack)
- **PostgreSQL** (same database used by the Next.js/Prisma app)

## Environment Variables

Set these before starting the Spring Boot service (using your Supabase Session Pooler or local PostgreSQL credentials):

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://aws-0-<region>.pooler.supabase.com:5432/postgres?sslmode=require"
$env:SPRING_DATASOURCE_USERNAME="postgres.<project-ref>"
$env:SPRING_DATASOURCE_PASSWORD="your-db-password"
$env:SPRING_INTERNAL_SECRET="optional-shared-secret"
```

And in the root `.env` for Next.js:

```env
SPRING_BOOT_URL="http://localhost:8080"
SPRING_INTERNAL_SECRET="optional-shared-secret"
```

## Run Locally

```powershell
cd backend
mvn spring-boot:run
```

The service starts on `http://localhost:8080`.

## Implemented Endpoints

- `GET /api/spring/health` — Service health check
- `GET /api/spring/bookings` — List user bookings
- `POST /api/spring/bookings` — Create booking with pessimistic lock & capacity check (`@Transactional`)
- `POST /api/spring/funding` — Record a funding contribution
- `GET /api/spring/funding/proposal/{proposalId}` — Proposal budget & funding summary
- `GET /api/spring/engagement/points` — User campus points & transaction ledger
- `POST /api/spring/engagement/points/award` — Admin endpoint to award points + send notification
- `GET /api/spring/engagement/notifications` — User notifications & unread count
- `GET /api/spring/analytics/summary` — Platform-wide KPIs and status/category breakdowns
- **Scheduler (`EventCompletionScheduler`)** — Runs every 15 minutes to mark past `ACCEPTED` events as `COMPLETED`, award completion points, and notify mentors.

Next.js proxies `/api/bookings`, `/api/funding`, and `/api/spring/*` to Spring Boot when `SPRING_BOOT_URL` is set, and falls back to Prisma if the Spring Boot service is offline.
