"""
Analysis Router - AI risk analysis endpoints.
"""
from fastapi import APIRouter, HTTPException, BackgroundTasks
from app.models.schemas import (
    DocumentAnalysisRequest, DocumentAnalysisResponse,
    VendorRiskAssessmentRequest, VendorRiskAssessmentResponse,
    KeywordExtractionRequest, KeywordExtractionResponse,
    RiskLevel
)
from app.services.risk_scorer import risk_engine
from app.services.notifier import notify_vendor_service, notify_document_service
import structlog

logger = structlog.get_logger()
router = APIRouter()


@router.post("/document", response_model=DocumentAnalysisResponse)
async def analyze_document(
        request: DocumentAnalysisRequest,
        background_tasks: BackgroundTasks):
    """
    Analyze a compliance document using NLP and return a risk score.
    Automatically notifies the document service with results.
    """
    logger.info("Analyzing document",
                document_id=request.document_id,
                vendor_id=request.vendor_id,
                document_type=request.document_type)

    if not request.document_text or len(request.document_text.strip()) < 50:
        raise HTTPException(status_code=400,
                            detail="Document text is too short for meaningful analysis")

    # Run risk analysis
    score, flagged, risk_factors, summary = risk_engine.analyze_document(
        request.document_text, request.document_type
    )

    risk_level = RiskLevel(risk_engine.get_risk_level(score))
    confidence = min(0.95, 0.5 + (len(request.document_text) / 10000) * 0.4)

    # Generate recommendations based on flags
    recommendations = []
    if score >= 75:
        recommendations.append("Escalate to legal team for contract review")
        recommendations.append("Consider contract renegotiation before renewal")
    elif score >= 50:
        recommendations.append("Flag for compliance officer review")
        recommendations.append("Request clarification on identified risk clauses")
    else:
        recommendations.append("Standard review process is sufficient")

    response = DocumentAnalysisResponse(
        document_id=request.document_id,
        vendor_id=request.vendor_id,
        risk_score=score,
        risk_level=risk_level,
        flagged_keywords=flagged,
        risk_factors=risk_factors,
        summary=summary,
        recommendations=recommendations,
        confidence=round(confidence, 3)
    )

    # Async: notify document service and vendor service with results
    background_tasks.add_task(
        notify_document_service,
        request.document_id,
        score,
        summary,
        ", ".join(flagged[:10])
    )

    logger.info("Document analysis complete",
                document_id=request.document_id,
                score=score,
                risk_level=risk_level)

    return response


@router.post("/vendor", response_model=VendorRiskAssessmentResponse)
async def assess_vendor_risk(
        request: VendorRiskAssessmentRequest,
        background_tasks: BackgroundTasks):
    """
    Calculate overall vendor risk score based on multiple factors.
    Notifies vendor service with the computed score.
    """
    logger.info("Assessing vendor risk",
                vendor_id=request.vendor_id,
                vendor_name=request.vendor_name)

    score, breakdown, key_factors, recommendations = risk_engine.calculate_vendor_risk(
        industry=request.industry,
        country=request.country,
        incident_count=request.incident_count,
        document_scores=request.document_risk_scores,
        data_access_level=request.data_access_level,
        contract_value=request.contract_value
    )

    risk_level = RiskLevel(risk_engine.get_risk_level(score))

    summary = (
        f"Vendor '{request.vendor_name}' in {request.industry} ({request.country}) "
        f"has been assessed with a {risk_level.value} risk level "
        f"(score: {score:.1f}/100). "
        f"{'Immediate attention required.' if score >= 75 else 'Regular monitoring recommended.'}"
    )

    response = VendorRiskAssessmentResponse(
        vendor_id=request.vendor_id,
        overall_risk_score=score,
        risk_level=risk_level,
        risk_breakdown=breakdown,
        key_risk_factors=key_factors,
        recommendations=recommendations,
        assessment_summary=summary
    )

    # Notify vendor service to update the score
    background_tasks.add_task(notify_vendor_service, request.vendor_id, score)

    return response


@router.post("/keywords", response_model=KeywordExtractionResponse)
async def extract_keywords(request: KeywordExtractionRequest):
    """Extract risk and compliance keywords from text."""
    if not request.text or len(request.text.strip()) < 10:
        raise HTTPException(status_code=400, detail="Text is too short")

    risky, compliance, entities, density = risk_engine.extract_keywords(request.text)

    return KeywordExtractionResponse(
        risky_keywords=risky,
        compliance_keywords=compliance,
        entity_mentions=entities,
        risk_density=density
    )


@router.get("/risk-keywords")
async def get_risk_keyword_catalog():
    """Returns the catalog of risk keywords used by the engine."""
    from app.services.risk_scorer import RISK_KEYWORDS
    return {
        "categories": {
            cat: {
                "description": config["description"],
                "weight": config["weight"],
                "keyword_count": len(config["keywords"])
            }
            for cat, config in RISK_KEYWORDS.items()
        },
        "total_keywords": sum(len(c["keywords"]) for c in RISK_KEYWORDS.values())
    }
