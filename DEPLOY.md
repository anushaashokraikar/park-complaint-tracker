# Deployment Guide — Public Park / Garden Maintenance Complaint Tracker

This project supports both a **Javalin Web Application** (`src.web.WebMain`) and the original **Swing Desktop Application** (`src.Main`), sharing the same MS Excel database (`data/park_tracker.xlsx`).

---

## Option 1: Deploy to a Live Public URL on Render (Free Tier)
The project includes `Dockerfile`, `render.yaml`, and `pom.xml` (configured with `maven-shade-plugin` to build `target/park-tracker-web.jar`).

1. **Create a GitHub repository** (e.g. `park-complaint-tracker`) and upload/push this project folder (`pom.xml`, `src/`, `Dockerfile`, `render.yaml`, `.dockerignore`).
2. **Sign in to [Render](https://render.com)** with GitHub.
3. Click **New +** -> **Blueprint** (or **Web Service**) -> select your repository.
4. Render detects `Dockerfile` and `render.yaml` automatically, builds `app.jar` with Maven, and starts Javalin on Render's `PORT` with health check `/health`.
5. Wait ~2 minutes for the build to finish — Render gives you a live public URL like:
   `https://park-complaint-tracker.onrender.com`

*(Note: Render's free tier uses an ephemeral filesystem, so `data/park_tracker.xlsx` re-seeds with demo data whenever the free instance sleeps/restarts unless you attach a persistent disk.)*

---

## Option 2: Run Locally or Share on College / Office Wi-Fi
- **Web App:** Double-click `run_web.bat` (or run `java -jar target\park-tracker-web.jar`).
  - Opens `http://localhost:8080` in your browser.
  - Other laptops/phones on the same Wi-Fi can open `http://<YOUR-IPV4>:8080` (check `ipconfig` for your IPv4 address).
- **Desktop App:** Double-click `run.bat` anytime to run the original Swing desktop GUI.

---

## Option 3: Portable Windows Bundle (USB / Submission)
Run `build_deploy_bundle.bat` to generate a self-contained folder at `deploy\ParkComplaintTracker\` with `start_web.bat` and `start_desktop.bat` that runs on any Windows PC with Java 17+.
