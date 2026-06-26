# Smart Traffic Control & Analysis System

A full-stack **Spring Boot 3 + MongoDB + Thymeleaf/JS** application for traffic
signal control, monitoring, accident reporting, route suggestion (Dijkstra), and
analytics. No external/paid APIs — the route engine and signal optimization are
pure Java, and charts use a locally vendored Chart.js.

## Tech stack
- Java 17, Spring Boot 3.3, Spring Security, Spring Data MongoDB
- Thymeleaf server-rendered pages + vanilla JS calling a JSON `/api` layer
- Bootstrap-style custom dark CSS, Chart.js (vendored under `static/js/vendor`)
- MongoDB (local, default `mongodb://localhost:27017/smart_traffic`)

## Prerequisites
- JDK 17, Maven 3.9+
- A running MongoDB on `localhost:27017`

### Starting MongoDB
This machine does **not** have MongoDB installed yet. Options:
- **Docker (simplest):**
  ```bash
  docker run -d --name mongo -p 27017:27017 mongo:7
  ```
- **Installer:** https://www.mongodb.com/try/download/community (start `mongod`)
- **Atlas / remote:** set the URI via env var:
  ```bash
  export MONGODB_URI="mongodb+srv://user:pass@cluster/smart_traffic"
  ```

## Run
```bash
mvn spring-boot:run
```
Then open http://localhost:8080 — it redirects to the login page.

On first start the app seeds demo data (idempotent).

### Demo accounts
| Role          | Username | Password    | Can do                                              |
|---------------|----------|-------------|-----------------------------------------------------|
| ADMIN         | admin    | admin123    | Everything incl. signal CRUD/delete                 |
| TRAFFIC_POLICE| police   | police123   | Log traffic, flip signal status, manage accidents   |
| USER          | user     | user123     | View dashboards, report accidents, check routes     |

New visitors can self-register (USER role only) at `/register`.

## Modules → where they live
| # | Module | Key files |
|---|--------|-----------|
| 1 | Authentication | `security/SecurityConfig`, `CustomUserDetailsService`, `RoleRedirectSuccessHandler`, `AuthController` |
| 2 | Dashboard | `PageController#dashboard`, `templates/dashboard.html` |
| 3 | Signal management (CRUD + status flip) | `TrafficSignalService`, `api/SignalApiController`, `signals.html` |
| 4 | Traffic monitoring | `TrafficDataService`, `api/TrafficDataApiController`, `monitoring.html` |
| 5 | Signal optimization (rule engine) | `SignalOptimizationService` |
| 6 | Accident reporting | `AccidentService`, `api/AccidentApiController`, `accidents.html` |
| 7 | Route suggestion (Dijkstra ×2) | `RouteService`, `api/RouteApiController`, `routes.html` |
| 8 | Analytics + charts | `AnalyticsService`, `api/AnalyticsApiController`, `reports.html` |
| 9 | Search & filter | client-side in `monitoring.html` / `accidents.html` / `signals.html` |
| 10 | Notifications | `NotificationService`, `api/NotificationApiController`, topbar in `fragments/layout.html` |
| 11–12 | Frontend pages & design | `templates/*.html`, `static/css/app.css`, `static/js/common.js` |
| 13–14 | Backend structure & security | layered `controller`/`service`/`repository`/`model`/`dto`, `exception/GlobalExceptionHandler` |
| 15 | Collections | `users`, `traffic_signals`, `traffic_data`, `accidents`, `routes`, `notifications` |

## Signal optimization rule
`> 100` vehicles → 90s green · `> 50` → 60s · otherwise → 30s.
Applied to all signals in an area whenever a traffic reading is logged.

## Route weighting
Each road edge has a distance and a congestion level with a multiplier
(LOW ×1.0, MEDIUM ×1.5, HIGH ×2.5). Dijkstra runs twice: by raw distance
(shortest) and by `distance × multiplier` (least congested).

## Notes
- CSRF is disabled so the JS `fetch` calls work without token wiring; re-enable
  for production and attach a CSRF token to requests.
- The seeder is safe to leave on — it only inserts when a collection is empty.
