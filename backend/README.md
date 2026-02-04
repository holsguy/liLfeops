# LifeOps Backend

FastAPI backend skeleton for LifeOps: auth, sync, and server-side features.

## Setup

1. **Create a virtualenv and install dependencies**

   ```bash
   cd backend
   python -m venv venv
   venv\Scripts\activate   # Windows
   pip install -r requirements.txt
   ```

2. **Environment**

   Copy `.env.example` to `.env` and set `JWT_SECRET` and optional `DATABASE_URL` (defaults to SQLite).

3. **Run**

   ```bash
   uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
   ```

   - API: http://localhost:8000  
   - Docs: http://localhost:8000/docs  

## Endpoints

- **Auth:** `POST /auth/register`, `POST /auth/token` (email/password → JWT)
- **User:** `GET /users/me`, `PATCH /users/me` (Bearer token)
- **Events:** `GET/POST /events`, `GET/PATCH /events/{id}/triage`
- **Tasks:** `GET/POST/PATCH/DELETE /tasks`, `GET/PATCH/DELETE /tasks/{id}`
- **Goals:** `GET/POST/PATCH/DELETE /goals`, `GET/PATCH/DELETE /goals/{id}`
- **Subscriptions:** `GET/POST/PATCH /subscriptions`, upsert by merchant

## Database

- Default: SQLite file `lifeops.db` in the backend directory.
- For production, set `DATABASE_URL` to a PostgreSQL connection string. `psycopg2-binary` is already in `requirements.txt`.

### Migrations (Alembic)

From the `backend/` directory:

```bash
# Create a new migration after changing app/models.py
alembic revision --autogenerate -m "description"

# Apply migrations
alembic upgrade head

# Rollback one revision
alembic downgrade -1
```

`alembic/env.py` reads `DATABASE_URL` from your `.env` (via `app.config`). If you already created tables with `create_all` (e.g. local SQLite), run `alembic stamp head` once so Alembic knows the DB is at the latest revision; on a **fresh** production Postgres DB, run `alembic upgrade head` only.

---

## Deploy

### Option A: Railway / Render (recommended)

1. Push the repo (include the `backend/` folder).
2. Create a new **Web Service**; set root to `backend` (or the repo root and start command from `backend`).
3. **Build:** no custom build needed if using **Nixpacks** (Railway/Render detect Python). Or set build command: `pip install -r requirements.txt`.
4. **Start:** `uvicorn app.main:app --host 0.0.0.0 --port $PORT` (Render/Railway set `PORT`).
5. **Env vars** (required):
   - `JWT_SECRET` — long random string (e.g. `openssl rand -hex 32`).
   - `DATABASE_URL` — PostgreSQL URL (e.g. from Railway Postgres or Render Postgres add-on).
   - `CORS_ORIGINS` — e.g. `https://yourapp.com,https://www.yourapp.com` (comma-separated).
6. Optional: add `Procfile` in `backend/` with `web: uvicorn app.main:app --host 0.0.0.0 --port $PORT` so the platform uses it automatically.
7. **After first deploy — run migrations:** From your machine (with `DATABASE_URL` in `.env` pointing at the production Postgres URL), run from `backend/`: `alembic upgrade head`. Alternatively, on Railway/Render you can add a one-off "release" or "post-deploy" command that runs `alembic upgrade head` before the web process starts.

### Option B: Docker

From the `backend/` directory:

```bash
docker build -t lifeops-api .
docker run -p 8000:8000 -e JWT_SECRET=your-secret -e DATABASE_URL=sqlite:///./lifeops.db lifeops-api
```

For production, use a PostgreSQL `DATABASE_URL` and consider a volume for persistent data if using SQLite (not recommended at scale).
