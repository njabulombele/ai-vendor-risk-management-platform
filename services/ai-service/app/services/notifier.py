"""
Notifier service - makes async callbacks to other microservices
after AI analysis is complete.
"""
import httpx
import structlog
from app.config import settings

logger = structlog.get_logger()


async def notify_document_service(document_id: str, risk_score: float,
                                    summary: str, flagged_keywords: str):
    """Notify the document service with AI analysis results."""
    url = f"{settings.document_service_url}/api/v1/documents/{document_id}/ai-analysis"
    payload = {
        "riskScore": risk_score,
        "summary": summary,
        "flaggedKeywords": flagged_keywords
    }
    try:
        async with httpx.AsyncClient(timeout=10.0) as client:
            response = await client.patch(url, json=payload)
            response.raise_for_status()
            logger.info("Document service notified", document_id=document_id, status=response.status_code)
    except httpx.HTTPError as e:
        logger.error("Failed to notify document service",
                     document_id=document_id, error=str(e))


async def notify_vendor_service(vendor_id: str, risk_score: float):
    """Notify the vendor service to update vendor risk score."""
    url = f"{settings.vendor_service_url}/api/v1/vendors/{vendor_id}/risk-score"
    payload = {"score": risk_score}
    try:
        async with httpx.AsyncClient(timeout=10.0) as client:
            response = await client.patch(url, json=payload)
            response.raise_for_status()
            logger.info("Vendor service notified", vendor_id=vendor_id, score=risk_score)
    except httpx.HTTPError as e:
        logger.error("Failed to notify vendor service",
                     vendor_id=vendor_id, error=str(e))
