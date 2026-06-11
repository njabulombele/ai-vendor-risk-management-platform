from pydantic_settings import BaseSettings
from typing import Optional


class Settings(BaseSettings):
    # App
    app_name: str = "VRM AI Analysis Service"
    debug: bool = False

    # Database
    database_url: str = "postgresql://vrm_user:vrm_password@localhost:5432/vrm_vendors"

    # Redis / Celery
    redis_url: str = "redis://localhost:6379"

    # Service URLs
    vendor_service_url: str = "http://localhost:8082"
    document_service_url: str = "http://localhost:8083"

    # JWT
    jwt_secret: str = "vrm-super-secret-jwt-key-2024-production-grade"

    # AWS
    aws_access_key_id: Optional[str] = None
    aws_secret_access_key: Optional[str] = None
    aws_region: str = "us-east-1"
    aws_s3_bucket: Optional[str] = None

    class Config:
        env_file = ".env"
        case_sensitive = False


settings = Settings()
