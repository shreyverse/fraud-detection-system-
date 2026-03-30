# Fraud Detection System

Full-stack demo: **React (Vite) UI** + **Java REST API** with rule-based fraud scoring (spending, location, velocity, time, merchant category).

## Repository layout

| Path | Purpose |
|------|--------|
| `standalone-server/` | **Recommended:** API with only **JDK** (`javac` + `java`). No Maven. |
| `fraud-detection-ui/` | React frontend (calls `http://localhost:8080/api`). |
| `fraud-detection-api/` | Optional Spring Boot API (needs **Maven**). Same routes under `/api`. |
| `*.java` (repo root) | Legacy command-line demo (`Main.java` + engine). Optional. |

More detail: [SETUP.md](SETUP.md).

---

## Prerequisites

- **Java 17+** (for the standalone API)
- **Node.js 18+** (for the UI)

---

## Run locally (no Maven)

**1. Start the API**

Windows:

```bat
cd standalone-server
run-api.bat
```

macOS / Linux:

```bash
cd standalone-server
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt && rm -f sources.txt
java -cp out com.frauddetection.standalone.StandaloneServer
```

API base URL: `http://localhost:8080/api`

**2. Start the UI** (new terminal)

```bash
cd fraud-detection-ui
npm install
npm run dev
```

Open the URL Vite prints (usually `http://localhost:5173`). Create a user, then submit transactions; risky amounts or categories (e.g. CRYPTO, GAMBLING) produce fraud alerts.

---

## Optional: Spring API (Maven)

```bash
cd fraud-detection-api
mvn spring-boot:run
```

---

## Push this project to GitHub

1. **Create** an empty repository on GitHub (no README/license if you already have them locally), copy its URL, e.g. `https://github.com/YOUR_USER/fraud-detection.git`.

2. **In the project folder** (`java_project`):

```bash
git init
git add .
git status
```

Confirm `git status` does **not** list `node_modules/`, `standalone-server/out/`, or `fraud-detection-api/target/` (they are ignored).

```bash
git commit -m "Initial commit: fraud detection UI and JDK standalone API"
git branch -M main
git remote add origin https://github.com/YOUR_USER/fraud-detection.git
git push -u origin main
```

Replace `YOUR_USER/fraud-detection` with your real repo path. Use **HTTPS** with a [personal access token](https://docs.github.com/en/authentication) or **SSH** (`git@github.com:YOUR_USER/fraud-detection.git`) if you prefer.

---

## Features (high level)

- Weighted risk score (0–100), severities LOW → CRITICAL, auto-block threshold on high scores
- REST: users, transaction analyze, alerts (see `SETUP.md` for endpoints)

---

## License

MIT (adjust if needed).
