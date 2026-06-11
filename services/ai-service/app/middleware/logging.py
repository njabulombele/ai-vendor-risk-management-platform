"""
Structured logging middleware for request/response logging.
"""
import time
import uuid
import structlog
from starlette.middleware.base import BaseHTTPMiddleware
from starlette.requests import Request
from starlette.responses import Response

logger = structlog.get_logger()


class StructuredLoggingMiddleware(BaseHTTPMiddleware):
    async def dispatch(self, request: Request, call_next) -> Response:
        trace_id = str(uuid.uuid4())[:8]
        start = time.time()

        structlog.contextvars.bind_contextvars(trace_id=trace_id)

        logger.info("Request started",
                    method=request.method,
                    path=request.url.path,
                    client=request.client.host if request.client else "unknown")

        response = await call_next(request)
        duration_ms = round((time.time() - start) * 1000, 2)

        logger.info("Request completed",
                    method=request.method,
                    path=request.url.path,
                    status_code=response.status_code,
                    duration_ms=duration_ms)

        structlog.contextvars.unbind_contextvars("trace_id")
        return response
