from datetime import datetime

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import settings
from app.database import Base, engine
from app.routers.auth import router as auth_router
from app.routers.users import router as users_router
from app.routers.events import router as events_router
from app.routers.tasks import router as tasks_router
from app.routers.goals import router as goals_router
from app.routers.subscriptions import router as subscriptions_router

Base.metadata.create_all(bind=engine)

app = FastAPI(
    title="LifeOps API",
    description="Backend for LifeOps — sync, auth, and server-side features",
    version="1.0.0",
)

origins = [o.strip() for o in settings.CORS_ORIGINS.split(",") if o.strip()]
app.add_middleware(
    CORSMiddleware,
    allow_origins=origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(auth_router)
app.include_router(users_router)
app.include_router(events_router)
app.include_router(tasks_router)
app.include_router(goals_router)
app.include_router(subscriptions_router)


@app.get("/")
def root():
    return {
        "message": "LifeOps API",
        "version": "1.0.0",
        "docs": "/docs",
    }


@app.get("/health")
def health():
    return {"status": "ok", "timestamp": datetime.utcnow().isoformat()}
