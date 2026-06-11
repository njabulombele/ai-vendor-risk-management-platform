"""
VRM AI Analysis Service
FastAPI service for vendor risk scoring, NLP analysis, and keyword extraction.
"""
from fastapi import FastAPI, HTTPException, BackgroundTasks, Depends, Header
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from typing import Optional
import structlog
import uvicorn

from app.config import settings
from app.routers import analysis, health
from app.middleware.logging import StructuredLoggingMiddleware

logger = structlog.get_logger()

app = FastAPI(
    title="VRM AI Analysis Service",
    description="AI-powered vendor risk scoring, NLP document analysis, and compliance checking",
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc",
)

# Middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)
app.add_middleware(StructuredLoggingMiddleware)

# Routers
app.include_router(health.router, prefix="/health", tags=["Health"])
app.include_router(analysis.router, prefix="/api/v1/analysis", tags=["Analysis"])


@app.on_event("startup")
async def startup_event():
    logger.info("AI Analysis Service starting up", version="1.0.0")


@app.on_event("shutdown")
async def shutdown_event():
    logger.info("AI Analysis Service shutting down")


if __name__ == "__main__":
    uvicorn.run("main:app", host="0.0.0.0", port=8084, reload=False)
