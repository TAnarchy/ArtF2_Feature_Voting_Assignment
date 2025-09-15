## Feature Voting System
## I used Cursor, if you watch the logs, I initially struggled to get it to autmoatically to print logs
## However, I was eventually able to just use "Cursor" chat export feature
## See hte logs/FINAL_LOGS.md file


A simple local-ready Feature Voting System with:
- Backend API (Node.js + Express + SQLite via better-sqlite3)
- Seed data on first run
- CORS enabled for any frontend (web or native)
- Minimal static web tester in `web/index.html`

### Prerequisites
- Node.js 18+ and npm
- Python (required for better-sqlite3 native compilation)

### Setup and Run (Backend)
```bash
cd backend
npm install
npm start
```
The API runs at `http://localhost:4000`.

**Note**: `better-sqlite3` requires Python for native compilation. If you get build errors:
- Windows: Install Python from python.org or use `npm install --python=python3`
- macOS: `xcode-select --install` then `npm install`
- Linux: `sudo apt-get install python3-dev` (Ubuntu/Debian) or equivalent

Endpoints:
- GET `/api/health` → `{ ok: true }`
- GET `/api/features` → `{ features: [...] }`
- POST `/api/features` body: `{ title, description? }` → `{ feature }`
- POST `/api/features/:id/upvote` → `{ feature }`

SQLite DB file is created at `backend/data/app.db` on first run with seed rows.

### Test with Web Client
Open `web/index.html` in your browser. It calls the API at `http://localhost:4000`.

### Android App (Emulator)
- Open Android Studio → File > Open → select the `android` folder
- Tools > Device Manager → Create Device (Pixel) → choose a system image → Finish
- Start the emulator (Play button)
- Ensure backend is running on your PC
- The app uses base URL `http://10.0.2.2:4000`
- Build/Run the `app` configuration in Android Studio

### Using from Native Android or other clients
Point your HTTP client to the same endpoints on your machine's IP (ensure your device can reach your computer on the network):
- Base URL: `http://YOUR_PC_IP:4000`

### Configuration
- Port: `PORT` env var (default 4000)

### Notes
- This is intentionally minimal for easy local testing. You can later add auth, rate limiting, pagination, etc.
