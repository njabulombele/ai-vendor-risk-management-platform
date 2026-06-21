from pydantic_settings import BaseSettings
from typing import Optional


class Settings(BaseSettings):
    app_name: str = "VRM AI Analysis Service"
    debug: bool = False
    database_url: str = "postgresql://vrm_user:vrm_password@localhost:5432/vrm_vendors"
    redis_url: str = "redis://localhost:6379"
    vendor_service_url: str = "http://localhost:8082"
    document_service_url: str = "http://localhost:8083"
    jwt_secret: str = "vrm-super-secret-jwt-key-2024-production-grade"
    aws_access_key_id: Optional[str] = None
    aws_secret_access_key: Optional[str] = None
    aws_region: str = "us-east-1"
    aws_s3_bucket: Optional[str] = None

    class Config:
        env_file = ".env"
        case_sensitive = False


settings = Settings()
