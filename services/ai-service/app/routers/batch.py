from fastapi import APIRouter, BackgroundTasks
from pydantic import BaseModel, Field
from typing import List, Optional
from app.services.risk_scorer import risk_engine
from app.services.notifier import notify_vendor_service
import structlog

logger = structlog.get_logger()
router = APIRouter()


class BatchVendorItem(BaseModel):
    vendor_id: str
    vendor_name: str
    industry: str
    country: str
    incident_count: int = 0
    data_access_level: Optional[str] = "STANDARD"
    document_risk_scores: Optional[List[float]] = None


class BatchAssessmentRequest(BaseModel):
    vendors: List[BatchVendorItem] = Field(..., min_length=1, max_length=50)
    notify_services: bool = True


class BatchVendorResult(BaseModel):
    vendor_id: str
    vendor_name: str
    overall_risk_score: float
    risk_level: str
    key_risk_factors: List[str]


class BatchAssessmentResponse(BaseModel):
    total_assessed: int
    critical_count: int
    high_count: int
    medium_count: int
    low_count: int
    average_score: float
    results: List[BatchVendorResult]


@router.post("/batch", response_model=BatchAssessmentResponse)
async def batch_assess_vendors(request: BatchAssessmentRequest, background_tasks: BackgroundTasks):
    logger.info("Batch vendor assessment started", count=len(request.vendors))

    results = []
    for item in request.vendors:
        score, _, key_factors, _ = risk_engine.calculate_vendor_risk(
            industry=item.industry,
            country=item.country,
            incident_count=item.incident_count,
            document_scores=item.document_risk_scores,
            data_access_level=item.data_access_level,
            contract_value=None
        )
        risk_level = risk_engine.get_risk_level(score)
        results.append(BatchVendorResult(
            vendor_id=item.vendor_id,
            vendor_name=item.vendor_name,
            overall_risk_score=score,
            risk_level=risk_level,
            key_risk_factors=key_factors
        ))
        if request.notify_services:
            background_tasks.add_task(notify_vendor_service, item.vendor_id, score)

    avg = round(sum(r.overall_risk_score for r in results) / len(results), 2)

    return BatchAssessmentResponse(
        total_assessed=len(results),
        critical_count=sum(1 for r in results if r.risk_level == "CRITICAL"),
        high_count=sum(1 for r in results if r.risk_level == "HIGH"),
        medium_count=sum(1 for r in results if r.risk_level == "MEDIUM"),
        low_count=sum(1 for r in results if r.risk_level == "LOW"),
        average_score=avg,
        results=results
    )
