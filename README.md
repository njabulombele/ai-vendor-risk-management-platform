# 🛡️ AI-Powered Vendor Risk & Compliance Management Platform

> A cloud-native microservices platform that helps companies assess, monitor, and reduce
> third-party vendor risk using automation, analytics, and AI.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green.svg)](https://spring.io/projects/spring-boot)
[![Python](https://img.shields.io/badge/Python-3.11-blue.svg)](https://python.org)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.104-teal.svg)](https://fastapi.tiangolo.com/)
[![React](https://img.shields.io/badge/React-18-61DAFB.svg)](https://reactjs.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg)](https://docker.com)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-336791.svg)](https://postgresql.org)

---

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Services](#services)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Testing with Postman](#testing-with-postman)
- [Environment Variables](#environment-variables)
- [CI/CD Pipeline](#cicd-pipeline)
- [Project Structure](#project-structure)
- [Default Credentials](#default-credentials)

---

## Overview

Every serious company works with vendors — payment providers, cloud services, SaaS tools,
suppliers. They must track risk levels, compliance documents, contracts, expiry dates,
security certifications, and incident history.

This platform **automates** that entire process. It is a production-grade SaaS system built
with real enterprise patterns — microservices, JWT auth, AI risk scoring, AWS S3 document
storage, Redis caching, circuit breakers, structured logging, and a full React dashboard.

### What The System Does

| Feature | Description |
|---------|-------------|
| **Vendor Onboarding** | Add vendors, assign risk categories, assign internal owners |
| **AI Risk Scoring** | NLP keyword extraction, weighted risk scoring, automated assessment |
| **Compliance Tracking** | Track ISO certs, expiry dates, missing documentation |
| **Incident Reporting** | Log incidents, categorize severity, track resolution |
| **Analytics Dashboard** | Risk heatmaps, trends, high-risk vendor lists, compliance gaps |
| **Audit Trail** | Every action logged, structured JSON, immutable history |
| **Notifications** | Automated email alerts for expiry and high-risk events |

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    React Frontend :3000                      │
│           (Dashboard, Vendors, Documents, Incidents)         │
└─────────────────────────┬───────────────────────────────────┘
                          │ HTTP
┌─────────────────────────▼───────────────────────────────────┐
│              API Gateway :8080 (Spring Cloud Gateway)        │
│         JWT Validation · Rate Limiting · Circuit Breakers    │
│              Trace ID Logging · Service Routing              │
└──┬──────────┬──────────┬──────────┬──────────┬─────────────┘
   │          │          │          │          │
   ▼          ▼          ▼          ▼          ▼
User       Vendor    Document    AI         Notification
Service    Service   Service     Analysis   Service
:8081      :8082     :8083       Service    :8085
(Java)     (Java)    (Java)      :8084      (Java)
                                 (Python)
   │          │          │
   └──────────┴──────────┘
              │
    ┌─────────┴──────────┐
    │                    │
PostgreSQL            Redis
(per-service DB)    (Cache + Rate Limit)
```

---

## Tech Stack

### Backend — Java
| Technology | Purpose |
|-----------|---------|
| Java 17 | Core language |
| Spring Boot 3.2 | Microservice framework |
| Spring Security + JWT | Authentication & authorization |
| Spring Cloud Gateway | API gateway, routing, rate limiting |
| Spring Data JPA / Hibernate | ORM and database access |
| PostgreSQL 15 | Relational database (one per service) |
| Redis 7 | Caching, rate limiting |
| Resilience4j | Circuit breakers |
| SpringDoc / Swagger UI | API documentation |
| Lombok | Boilerplate reduction |

### AI Service — Python
| Technology | Purpose |
|-----------|---------|
| Python 3.11 | Core language |
| FastAPI | REST API framework |
| Pydantic v2 | Request/response validation |
| structlog | Structured JSON logging |
| httpx | Async HTTP callbacks to other services |
| boto3 | AWS S3 integration |

### Frontend
| Technology | Purpose |
|-----------|---------|
| React 18 | UI framework |
| React Router v6 | Client-side routing |
| Recharts | Risk charts, bar charts, pie charts |
| Axios | HTTP client with JWT interceptor |
| Zustand | Lightweight state management |
| TailwindCSS | Utility-first styling |

### Infrastructure
| Technology | Purpose |
|-----------|---------|
| Docker | Containerization |
| Docker Compose | Local multi-service orchestration |
| GitHub Actions | CI/CD pipeline |
| AWS S3 | Document storage (encrypted at rest) |
| AWS RDS | Production PostgreSQL |
| AWS EC2 | Production deployment target |

---

## Services

### 1. User Service (`:8081`)
Handles authentication, user management, and audit logging.

**Roles:** `ADMIN` · `RISK_ANALYST` · `COMPLIANCE_OFFICER` · `VIEWER`

Key endpoints:
- `POST /api/v1/auth/login` — get JWT token
- `POST /api/v1/auth/register` — create new user
- `GET  /api/v1/users` — list all users (Admin only)
- `GET  /api/v1/audit-logs` — immutable audit trail

### 2. Vendor Service (`:8082`)
Full vendor lifecycle management and incident tracking.

Key endpoints:
- `POST /api/v1/vendors` — onboard a vendor
- `GET  /api/v1/vendors` — list all vendors (paginated)
- `GET  /api/v1/vendors/risk-summary` — dashboard analytics
- `GET  /api/v1/vendors/search?query=` — search vendors
- `POST /api/v1/vendors/{id}/incidents` — report an incident
- `GET  /api/v1/incidents` — all incidents across vendors

### 3. Document Service (`:8083`)
Compliance document management with AWS S3 storage.

Key endpoints:
- `POST /api/v1/documents/upload` — upload document to S3
- `GET  /api/v1/documents/{id}/download-url` — pre-signed S3 URL (15 min)
- `GET  /api/v1/documents/expiring?daysAhead=30` — expiry alerts
- `GET  /api/v1/documents/vendor/{vendorId}` — vendor documents

### 4. AI Analysis Service (`:8084`)
NLP-powered risk scoring engine. No authentication required.

Key endpoints:
- `POST /api/v1/analysis/document` — analyze document text, return risk score
- `POST /api/v1/analysis/vendor` — calculate overall vendor risk score
- `POST /api/v1/analysis/keywords` — extract risk/compliance keywords
- `GET  /api/v1/analysis/risk-keywords` — view the risk keyword catalog
- `GET  /health` — health check

### 5. Notification Service (`:8085`)
Email alerts and scheduled compliance reminders.

Key endpoints:
- `POST /api/v1/notifications/send-document-expiry` — trigger expiry alert
- `POST /api/v1/notifications/send-high-risk-alert` — trigger risk alert
- `GET  /api/v1/notifications/logs` — notification history
- `GET  /api/v1/notifications/stats` — sent/failed counts

### 6. API Gateway (`:8080`)
Central entry point — validates JWT, routes requests, enforces rate limits.

---

## Getting Started

### Prerequisites
- Docker Desktop 4.x+
- Git

### 1. Clone the repository
```bash
git clone https://github.com/njabulombele/ai-vendor-risk-management-platform.git
cd ai-vendor-risk-management-platform
```

### 2. Create environment file
```bash
cp .env.example .env
```

Edit `.env` with your values (AWS keys for S3, mail credentials for email alerts).
For local development the defaults work fine without AWS or mail configured.

### 3. Start all services (including React dashboard)
```bash
docker-compose --profile frontend up --build
```

This starts **9 containers**:
- `vrm-postgres` — PostgreSQL (port 5432)
- `vrm-redis` — Redis (port 6379)
- `vrm-user-service` — port 8081
- `vrm-vendor-service` — port 8082
- `vrm-document-service` — port 8083
- `vrm-ai-service` — port 8084
- `vrm-notification-service` — port 8085
- `vrm-api-gateway` — port 8080
- `vrm-frontend` — port 3000

> First build takes ~5-8 minutes to download base images and compile.
> Subsequent starts take ~30 seconds.

### 4. Open the platform
- **React Dashboard:** http://localhost:3000
- **API Gateway:** http://localhost:8080

---

## API Documentation

Each service exposes Swagger UI once running:

| Service | Swagger URL |
|---------|-------------|
| User Service | http://localhost:8081/swagger-ui.html |
| Vendor Service | http://localhost:8082/swagger-ui.html |
| Document Service | http://localhost:8083/swagger-ui.html |
| Notification Service | http://localhost:8085/swagger-ui.html |
| AI Service (ReDoc) | http://localhost:8084/docs |
| AI Service (Swagger) | http://localhost:8084/redoc |

### How to use Swagger UI
1. Open any Swagger URL above
2. Scroll to `POST /api/v1/auth/login` (User Service)
3. Click **Try it out** → enter credentials → **Execute**
4. Copy the `token` from the response
5. Click **Authorize 🔒** at the top of the page
6. Enter: `Bearer <paste token here>`
7. Click **Authorize** → all endpoints are now unlocked

---

## Testing with Postman

### Step 1 — Login and get token

```
Method:  POST
URL:     http://localhost:8081/api/v1/auth/login
Headers: Content-Type: application/json
Body:
{
    "email": "admin@platform.com",
    "password": "admin123"
}
```

Response gives you a `token`. Copy it.

### Step 2 — Set Authorization on all protected requests

In Postman → **Authorization tab** → Type: **Bearer Token** → paste token value.

### Step 3 — Create a vendor

```
Method:  POST
URL:     http://localhost:8082/api/v1/vendors
Auth:    Bearer <token>
Body:
{
    "name": "Acme Financial Services",
    "registrationNumber": "REG-2024-001",
    "country": "US",
    "industry": "Financial Services",
    "riskCategory": "HIGH",
    "website": "https://acme.com",
    "description": "Payment processing vendor",
    "primaryContactName": "John Smith",
    "primaryContactEmail": "john@acme.com"
}
```

Copy the `id` from the response for the next steps.

### Step 4 — Run AI risk analysis on a document

```
Method:  POST
URL:     http://localhost:8084/api/v1/analysis/document
Auth:    None required
Body:
{
    "document_id": "doc-001",
    "vendor_id": "<paste vendor id here>",
    "document_type": "CONTRACT",
    "document_text": "This contract includes unlimited liability clauses. The vendor has full admin access to all production systems. Data breach notification may be waived. Sub-processors may share data with third parties without prior consent. Termination without cause is permitted.",
    "vendor_name": "Acme Financial Services"
}
```

Returns: `risk_score`, `risk_level`, `flagged_keywords`, `recommendations`.

### Step 5 — Get risk summary dashboard

```
Method:  GET
URL:     http://localhost:8082/api/v1/vendors/risk-summary
Auth:    Bearer <token>
```

### Step 6 — Report an incident

```
Method:  POST
URL:     http://localhost:8082/api/v1/vendors/<vendor-id>/incidents
Auth:    Bearer <token>
Body:
{
    "title": "Unauthorized data access detected",
    "description": "Vendor accessed production database outside agreed scope",
    "severity": "CRITICAL"
}
```

### Step 7 — Get expiring compliance documents

```
Method:  GET
URL:     http://localhost:8083/api/v1/documents/expiring?daysAhead=30
Auth:    Bearer <token>
```

### Step 8 — Assess vendor risk with AI

```
Method:  POST
URL:     http://localhost:8084/api/v1/analysis/vendor
Auth:    None required
Body:
{
    "vendor_id": "<paste vendor id>",
    "vendor_name": "Acme Financial Services",
    "industry": "Financial Services",
    "country": "US",
    "incident_count": 2,
    "data_access_level": "FULL",
    "contract_value": 500000,
    "document_risk_scores": [65.5, 42.0, 78.3]
}
```

### Complete Postman Reference

| Action | Method | URL | Auth |
|--------|--------|-----|------|
| Login | POST | `http://localhost:8081/api/v1/auth/login` | None |
| Register user | POST | `http://localhost:8081/api/v1/auth/register` | None |
| Get all users | GET | `http://localhost:8081/api/v1/users` | Bearer |
| Audit logs | GET | `http://localhost:8081/api/v1/audit-logs` | Bearer |
| Create vendor | POST | `http://localhost:8082/api/v1/vendors` | Bearer |
| Get all vendors | GET | `http://localhost:8082/api/v1/vendors` | Bearer |
| Get one vendor | GET | `http://localhost:8082/api/v1/vendors/{id}` | Bearer |
| Search vendors | GET | `http://localhost:8082/api/v1/vendors/search?query=` | Bearer |
| Risk summary | GET | `http://localhost:8082/api/v1/vendors/risk-summary` | Bearer |
| Filter by risk | GET | `http://localhost:8082/api/v1/vendors/by-risk-category?category=HIGH` | Bearer |
| Update vendor | PUT | `http://localhost:8082/api/v1/vendors/{id}` | Bearer |
| Delete vendor | DELETE | `http://localhost:8082/api/v1/vendors/{id}` | Bearer |
| Report incident | POST | `http://localhost:8082/api/v1/vendors/{id}/incidents` | Bearer |
| Get all incidents | GET | `http://localhost:8082/api/v1/incidents` | Bearer |
| Resolve incident | PATCH | `http://localhost:8082/api/v1/incidents/{id}/resolve` | Bearer |
| Upload document | POST | `http://localhost:8083/api/v1/documents/upload` | Bearer |
| Get document | GET | `http://localhost:8083/api/v1/documents/{id}` | Bearer |
| Download URL | GET | `http://localhost:8083/api/v1/documents/{id}/download-url` | Bearer |
| Expiring docs | GET | `http://localhost:8083/api/v1/documents/expiring?daysAhead=30` | Bearer |
| Vendor docs | GET | `http://localhost:8083/api/v1/documents/vendor/{vendorId}` | Bearer |
| Analyze document | POST | `http://localhost:8084/api/v1/analysis/document` | None |
| Assess vendor | POST | `http://localhost:8084/api/v1/analysis/vendor` | None |
| Extract keywords | POST | `http://localhost:8084/api/v1/analysis/keywords` | None |
| Risk keywords | GET | `http://localhost:8084/api/v1/analysis/risk-keywords` | None |
| AI health | GET | `http://localhost:8084/health` | None |
| Send expiry alert | POST | `http://localhost:8085/api/v1/notifications/send-document-expiry` | Bearer |
| Notification logs | GET | `http://localhost:8085/api/v1/notifications/logs` | Bearer |

---

## Environment Variables

Copy `.env.example` to `.env` and fill in your values:

```env
# JWT — change this in production (min 32 characters)
JWT_SECRET=vrm-super-secret-jwt-key-2024-production-grade

# AWS S3 — for document upload/download
AWS_ACCESS_KEY_ID=your-aws-access-key
AWS_SECRET_ACCESS_KEY=your-aws-secret-key
AWS_S3_BUCKET=vrm-documents-bucket
AWS_REGION=us-east-1

# Email alerts (SMTP)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=noreply@yourcompany.com
MAIL_PASSWORD=your-app-password
```

> For local development, only `JWT_SECRET` is required. AWS and mail settings
> will fail gracefully if not configured.

---

## CI/CD Pipeline

GitHub Actions workflows are in `.github/workflows/`:

### `ci.yml` — Continuous Integration
Triggers on every push to `main` and `develop`:

1. **Test Java Services** — runs `mvn clean verify` for all 5 Java services
   against a live PostgreSQL + Redis container
2. **Test AI Service** — installs Python deps, runs flake8 lint, runs pytest
3. **Test Frontend** — `npm ci`, `npm test`, `npm run build`
4. **Build & Push Docker images** — builds and pushes to GitHub Container
   Registry (only on `main` branch pushes)
5. **Security Scan** — Trivy vulnerability scanner, results uploaded to
   GitHub Security tab

### `cd.yml` — Continuous Deployment
Triggers when CI pipeline succeeds on `main`:

1. SSH into AWS EC2 instance
2. Pull latest Docker images from GHCR
3. Rolling restart with `docker-compose up -d`
4. Health check confirms deployment success

### Required GitHub Secrets for CD

| Secret | Description |
|--------|-------------|
| `EC2_HOST` | Your EC2 public IP or hostname |
| `EC2_USER` | SSH username (usually `ubuntu` or `ec2-user`) |
| `EC2_SSH_KEY` | Private SSH key for EC2 access |

---

## Project Structure

```
ai-vendor-risk-management-platform/
├── docker-compose.yml           # Full platform orchestration
├── .env.example                 # Environment variable template
├── .github/
│   └── workflows/
│       ├── ci.yml               # CI pipeline
│       └── cd.yml               # CD pipeline (AWS EC2)
├── infrastructure/
│   └── postgres/
│       └── init-multiple-dbs.sh # Creates all databases on startup
├── frontend/                    # React dashboard
│   ├── src/
│   │   ├── api/                 # Axios API clients
│   │   ├── components/          # Reusable UI components
│   │   ├── pages/               # Dashboard, Vendors, Documents, etc.
│   │   └── store/               # Zustand auth store
│   └── Dockerfile.dev
└── services/
    ├── api-gateway/             # Spring Cloud Gateway
    ├── user-service/            # Auth + JWT + Audit logs
    ├── vendor-service/          # Vendor CRUD + Incidents
    ├── document-service/        # S3 document management
    ├── ai-service/              # Python FastAPI risk scoring
    └── notification-service/    # Email alerts + scheduling
```

---

## Default Credentials

Three users are seeded automatically on first startup:

| Role | Email | Password |
|------|-------|----------|
| **Admin** | `admin@platform.com` | `admin123` |
| **Risk Analyst** | `analyst@platform.com` | `analyst123` |
| **Compliance Officer** | `compliance@platform.com` | `compliance123` |

---

## AI Risk Scoring Engine

The AI service uses a weighted keyword analysis engine with 8 risk categories:

| Category | Weight | Examples |
|----------|--------|---------|
| Data Breach History | 20 | `data breach`, `unauthorized access`, `ransomware` |
| Compliance Gaps | 18 | `non-compliant`, `failed audit`, `regulatory action` |
| Liability Clauses | 15 | `unlimited liability`, `waive all liability`, `indemnify` |
| Access Control | 16 | `privileged access`, `admin access`, `unrestricted` |
| Financial Risk | 14 | `insolvency`, `bankruptcy`, `default` |
| Data Sharing | 12 | `share data with third parties`, `sub-processors` |
| Jurisdiction | 8 | `offshore`, `foreign jurisdiction`, `arbitration` |
| Termination | 10 | `immediate termination`, `terminate without cause` |

Risk levels: **CRITICAL** (75-100) · **HIGH** (50-74) · **MEDIUM** (25-49) · **LOW** (0-24)

---

## Security Features

- JWT tokens (HS256, 24-hour expiry)
- BCrypt password hashing (strength 12)
- Role-based access control (RBAC) on every endpoint
- AWS S3 server-side encryption (AES-256) for all documents
- Pre-signed URLs for document downloads (15-minute expiry)
- Redis-based rate limiting on the API Gateway
- Resilience4j circuit breakers on all downstream calls
- Immutable audit trail for all platform actions
- Non-root Docker containers (security hardened images)

---

## License

MIT License — feel free to use this as a portfolio project or starting point.

---

*Built with Spring Boot · FastAPI · React · Docker · AWS*
