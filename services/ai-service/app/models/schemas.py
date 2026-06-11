"""
Pydantic schemas for AI service request/response models.
"""
from pydantic import BaseModel, Field
from typing import Optional, List
from enum import Enum


class RiskLevel(str, Enum):
    CRITICAL = "CRITICAL"
    HIGH = "HIGH"
    MEDIUM = "MEDIUM"
    LOW = "LOW"


class DocumentAnalysisRequest(BaseModel):
    document_id: str = Field(..., description="Document ID from document service")
    vendor_id: str = Field(..., description="Vendor ID")
    document_type: str = Field(..., description="Type of compliance document")
    document_text: str = Field(..., description="Extracted text content from the document")
    vendor_name: Optional[str] = None

    class Config:
        json_schema_extra = {
            "example": {
                "document_id": "doc-123",
                "vendor_id": "vendor-456",
                "document_type": "CONTRACT",
                "document_text": "This agreement contains unlimited liability clauses...",
                "vendor_name": "Acme Corp"
            }
        }


class DocumentAnalysisResponse(BaseModel):
    document_id: str
    vendor_id: str
    risk_score: float = Field(..., ge=0.0, le=100.0, description="Risk score 0-100")
    risk_level: RiskLevel
    flagged_keywords: List[str]
    risk_factors: List[str]
    summary: str
    recommendations: List[str]
    confidence: float = Field(..., ge=0.0, le=1.0)


class VendorRiskAssessmentRequest(BaseModel):
    vendor_id: str
    vendor_name: str
    industry: str
    country: str
    contract_value: Optional[float] = None
    data_access_level: Optional[str] = None  # NONE, LIMITED, STANDARD, FULL
    incident_count: int = 0
    document_risk_scores: Optional[List[float]] = None

    class Config:
        json_schema_extra = {
            "example": {
                "vendor_id": "vendor-123",
                "vendor_name": "Acme Corp",
                "industry": "Financial Services",
                "country": "US",
                "contract_value": 500000,
                "data_access_level": "STANDARD",
                "incident_count": 2,
                "document_risk_scores": [45.0, 32.0, 68.0]
            }
        }


class VendorRiskAssessmentResponse(BaseModel):
    vendor_id: str
    overall_risk_score: float = Field(..., ge=0.0, le=100.0)
    risk_level: RiskLevel
    risk_breakdown: dict
    key_risk_factors: List[str]
    recommendations: List[str]
    assessment_summary: str


class KeywordExtractionRequest(BaseModel):
    text: str
    document_type: Optional[str] = None


class KeywordExtractionResponse(BaseModel):
    risky_keywords: List[str]
    compliance_keywords: List[str]
    entity_mentions: List[str]
    risk_density: float  # ratio of risky to total meaningful words
