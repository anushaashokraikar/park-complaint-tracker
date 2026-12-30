# Public Park / Garden Maintenance Complaint Tracker

A Java desktop + web application for reporting, validating, assigning, and resolving public park and garden maintenance issues, backed by **Microsoft Excel (`.xlsx`)** via Apache POI.

## Features
- **Role-Based Access**: Citizens, Park Administrators, and Maintenance Staff
- **Complaint & Emergency Reporting**: Park name, location, issue category, priority emergency flag, and photo evidence upload
- **Complaint Date & Validation Tracker**: Reported date, last updated timestamp, and admin validation (`PENDING_REVIEW`, `VALIDATED`, `INVALID`)
- **Status Workflow**: `PENDING` → `ASSIGNED` → `IN_PROGRESS` → `RESOLVED` / `REJECTED`
- **Feedback & Ratings**: Citizens can rate resolved work (1–5 stars) and leave feedback
- **Community Suggestions & Lost & Found Desk**: Dedicated tabs for park improvement suggestions and lost/found item tracking
- **Shared Excel Storage**: Persists all records in `data/park_tracker.xlsx` (`Users`, `Complaints`, `Suggestions`, `LostAndFound`)

## Demo Accounts
| Role | Username | Password |
| :--- | :--- | :--- |
| Citizen | `citizen1` | `citizen123` |
| Admin | `admin` | `admin123` |
| Maintenance Staff | `staff1` | `staff123` |

## Running Locally
- **Web App (Javalin on `http://localhost:8080`)**:
  ```bat
  run_web.bat
  ```
  Or using Maven:
  ```bat
  mvn package
  java -jar target/park-tracker-web.jar
  ```
- **Desktop App (Java Swing)**:
  ```bat
  run.bat
  ```

## Cloud Deployment (Docker / Render)
The included `Dockerfile` builds `target/park-tracker-web.jar` and starts Javalin bound to `0.0.0.0` on the `PORT` environment variable (default `8080`). See [DEPLOY.md](DEPLOY.md) for Render and portable bundle instructions.
