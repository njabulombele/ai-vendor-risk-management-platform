"""
Risk Scoring Engine

Core AI logic for vendor and document risk scoring.
Uses keyword analysis, NLP patterns, and weighted scoring.
"""
import re
from typing import List, Tuple, Dict, Optional
import structlog

logger = structlog.get_logger()

# Risk keyword categories with weights
RISK_KEYWORDS: Dict[str, Dict] = {
    "liability": {
        "keywords": [
            "unlimited liability", "no liability cap", "waive all liability",
            "sole discretion", "indemnify", "indemnification", "hold harmless"
        ],
        "weight": 15,
        "description": "Unlimited or broad liability clauses"
    },
    "data_breach": {
        "keywords": [
            "data breach", "security incident", "unauthorized access",
            "data loss", "data leak", "cybersecurity incident", "ransomware"
        ],
        "weight": 20,
        "description": "Data breach and security incident history"
    },
    "termination": {
        "keywords": [
            "immediate termination", "terminate without cause", "unilateral termination",
            "no notice period", "instant termination"
        ],
        "weight": 10,
        "description": "Unfavorable termination clauses"
    },
    "data_sharing": {
        "keywords": [
            "share data with third parties", "sell data", "transfer personal data",
            "data processing agreement", "sub-processors", "data transfer"
        ],
        "weight": 12,
        "description": "Data sharing and transfer provisions"
    },
    "compliance_gaps": {
        "keywords": [
            "non-compliant", "failed audit", "violation", "regulatory action",
            "enforcement action", "fine", "penalty", "cease and desist"
        ],
        "weight": 18,
        "description": "Compliance violations and gaps"
    },
    "jurisdiction": {
        "keywords": [
            "governing law", "jurisdiction", "arbitration", "dispute resolution",
            "foreign jurisdiction", "offshore"
        ],
        "weight": 8,
        "description": "Jurisdictional and legal risks"
    },
    "financial_risk": {
        "keywords": [
            "insolvency", "bankruptcy", "financial distress", "credit risk",
            "default", "late payment", "overdue"
        ],
        "weight": 14,
        "description": "Financial stability concerns"
    },
    "access_control": {
        "keywords": [
            "privileged access", "admin access", "root access", "superuser",
            "unrestricted access", "bypass controls"
        ],
        "weight": 16,
        "description": "Excessive or uncontrolled access"
    }
}

# High-risk countries based on regulatory considerations
HIGH_RISK_COUNTRIES = {
    "sanctioned": ["IR", "KP", "SY", "CU", "VE"],
    "elevated": ["RU", "BY", "MM"]
}

# High-risk industries
HIGH_RISK_INDUSTRIES = [
    "financial services", "healthcare", "government", "defense",
    "critical infrastructure", "energy", "telecommunications"
]


class RiskScoringEngine:
    """
    Calculates risk scores for documents and vendors using NLP
    keyword extraction and weighted factor analysis.
    """

    def analyze_document(self, text: str, document_type: str) -> Tuple[float, List[str], List[str], str]:
        """
        Analyze document text and return (score, flagged_keywords, risk_factors, summary).
        Score is 0-100 where 100 is highest risk.
        """
        text_lower = text.lower()
        total_score = 0.0
        flagged = []
        risk_factors = []

        # Scan each risk category
        for category, config in RISK_KEYWORDS.items():
            category_hits = []
            for keyword in config["keywords"]:
                if keyword.lower() in text_lower:
                    category_hits.append(keyword)

            if category_hits:
                # Score contribution based on number of hits and weight
                hit_ratio = min(len(category_hits) / len(config["keywords"]), 1.0)
                score_contribution = config["weight"] * hit_ratio
                total_score += score_contribution
                flagged.extend(category_hits)
                risk_factors.append(
                    f"{config['description']}: found {len(category_hits)} indicator(s)"
                )

        # Document-type specific adjustments
        if document_type == "CONTRACT":
            total_score *= 1.2  # contracts carry more weight
        elif document_type in ["SOC2_REPORT", "PENETRATION_TEST_REPORT"]:
            total_score *= 0.8  # these docs naturally mention risks in context

        # Normalize to 0-100
        total_score = min(total_score, 100.0)

        # Generate summary
        summary = self._generate_document_summary(
            total_score, risk_factors, document_type, len(flagged)
        )

        logger.info("Document analyzed",
                    document_type=document_type,
                    score=round(total_score, 2),
                    flagged_count=len(flagged))

        return round(total_score, 2), list(set(flagged)), risk_factors, summary

    def calculate_vendor_risk(self,
                               industry: str,
                               country: str,
                               incident_count: int,
                               document_scores: Optional[List[float]],
                               data_access_level: Optional[str],
                               contract_value: Optional[float]) -> Tuple[float, Dict, List[str], List[str]]:
        """
        Calculate overall vendor risk score.
        Returns (score, breakdown, key_factors, recommendations).
        """
        breakdown = {}

        # 1. Industry risk (0-25 points)
        industry_score = 25.0 if any(h in industry.lower() for h in HIGH_RISK_INDUSTRIES) else 10.0
        breakdown["industry_risk"] = round(industry_score, 2)

        # 2. Geographical risk (0-20 points)
        country_upper = country.upper()
        if country_upper in HIGH_RISK_COUNTRIES["sanctioned"]:
            geo_score = 20.0
        elif country_upper in HIGH_RISK_COUNTRIES["elevated"]:
            geo_score = 15.0
        else:
            geo_score = 5.0
        breakdown["geographical_risk"] = round(geo_score, 2)

        # 3. Incident history (0-25 points)
        incident_score = min(incident_count * 8.0, 25.0)
        breakdown["incident_risk"] = round(incident_score, 2)

        # 4. Document risk (0-20 points)
        if document_scores:
            avg_doc_score = sum(document_scores) / len(document_scores)
            doc_risk = (avg_doc_score / 100.0) * 20.0
        else:
            doc_risk = 10.0  # unknown = moderate risk
        breakdown["document_risk"] = round(doc_risk, 2)

        # 5. Data access level (0-10 points)
        access_scores = {"NONE": 0, "LIMITED": 3, "STANDARD": 6, "FULL": 10}
        access_score = access_scores.get(data_access_level or "STANDARD", 6)
        breakdown["data_access_risk"] = float(access_score)

        # Total score
        total = sum(breakdown.values())
        total = min(total, 100.0)

        # Key risk factors
        key_factors = []
        if industry_score >= 20:
            key_factors.append(f"High-risk industry: {industry}")
        if geo_score >= 15:
            key_factors.append(f"Elevated geographical risk: {country}")
        if incident_count > 0:
            key_factors.append(f"{incident_count} historical incident(s) on record")
        if doc_risk >= 15:
            key_factors.append("High average document risk score")
        if access_score >= 8:
            key_factors.append("Full or elevated data access privileges")

        # Recommendations
        recommendations = self._generate_vendor_recommendations(
            total, industry_score, geo_score, incident_count, doc_risk, access_score
        )

        logger.info("Vendor risk calculated",
                    total_score=round(total, 2),
                    breakdown=breakdown)

        return round(total, 2), breakdown, key_factors, recommendations

    def extract_keywords(self, text: str) -> Tuple[List[str], List[str], List[str], float]:
        """Extract risk keywords and compliance keywords from text."""
        text_lower = text.lower()
        risky = []
        for config in RISK_KEYWORDS.values():
            for kw in config["keywords"]:
                if kw.lower() in text_lower:
                    risky.append(kw)

        compliance_terms = [
            "iso 27001", "soc 2", "gdpr", "hipaa", "pci dss", "nist",
            "encryption", "access control", "audit trail", "data protection",
            "privacy policy", "security policy", "disaster recovery", "business continuity"
        ]
        compliance_found = [t for t in compliance_terms if t in text_lower]

        # Simple named entity extraction (organizations, countries)
        # In production, this would use spaCy NER
        words = re.findall(r'\b[A-Z][a-zA-Z]+(?:\s+[A-Z][a-zA-Z]+)*\b', text)
        entities = list(set(words[:20]))  # top 20 unique proper nouns

        # Risk density
        total_words = len(text.split())
        risk_density = len(risky) / max(total_words, 1)

        return risky, compliance_found, entities, round(risk_density, 4)

    def get_risk_level(self, score: float) -> str:
        if score >= 75:
            return "CRITICAL"
        elif score >= 50:
            return "HIGH"
        elif score >= 25:
            return "MEDIUM"
        return "LOW"

    def _generate_document_summary(self, score: float, risk_factors: List[str],
                                    doc_type: str, flag_count: int) -> str:
        level = self.get_risk_level(score)
        if not risk_factors:
            return (f"The {doc_type.replace('_', ' ').title()} document appears low-risk "
                    f"with no significant risk indicators detected. Risk score: {score:.1f}/100.")
        return (f"AI analysis of this {doc_type.replace('_', ' ').title()} document identified "
                f"{flag_count} risk indicator(s) across {len(risk_factors)} category(ies), "
                f"resulting in a {level} risk classification (score: {score:.1f}/100). "
                f"Key concerns: {', '.join(f.split(':')[0] for f in risk_factors[:3])}.")

    def _generate_vendor_recommendations(self, total: float, industry: float,
                                          geo: float, incidents: int,
                                          doc_risk: float, access: float) -> List[str]:
        recs = []
        if total >= 75:
            recs.append("Conduct immediate comprehensive security and compliance review")
            recs.append("Escalate to senior risk committee for approval")
        if geo >= 15:
            recs.append("Verify regulatory compliance for cross-border data transfers")
            recs.append("Ensure appropriate GDPR/data transfer safeguards are in place")
        if incidents > 2:
            recs.append("Review incident history and remediation measures in detail")
            recs.append("Require incident response plan documentation")
        if doc_risk >= 15:
            recs.append("Request updated compliance certifications")
            recs.append("Negotiate contractual risk mitigation clauses")
        if access >= 8:
            recs.append("Implement principle of least privilege for vendor access")
            recs.append("Establish quarterly access reviews")
        if not recs:
            recs.append("Continue standard monitoring cadence")
            recs.append("Schedule annual compliance review")
        return recs


# Singleton instance
risk_engine = RiskScoringEngine()
