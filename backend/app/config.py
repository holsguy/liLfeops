from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    # Database (SQLite for dev; use postgresql://... for production)
    DATABASE_URL: str = "sqlite:///./lifeops.db"

    # JWT
    JWT_SECRET: str = "change-me-in-production"
    JWT_ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 60 * 24 * 7  # 7 days

    # CORS (comma-separated origins)
    CORS_ORIGINS: str = "http://localhost:3000,http://localhost:8080"

    class Config:
        env_file = ".env"
        extra = "ignore"


settings = Settings()
