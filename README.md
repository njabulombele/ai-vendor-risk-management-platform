# AI-Powered Vendor Risk & Compliance Management Platform

> A cloud-native microservices platform that helps companies assess, monitor, and reduce third-party vendor risk using automation, analytics, and AI.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        React Frontend                           │
└──────────────────────────┬──────────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────────┐
│                    API Gateway :8080                            │
│              (Rate Limiting, Routing, Logging)                  │
└──┬──────────┬──────────┬──────────┬──────────┬─────────────────┘
   │          │          │          │          │
   ▼          ▼          ▼          ▼          ▼
User      Vendor    Document    AI Analysis  Notification
Service   Service   Service     Service      Service
:8081     :8082     :8083       :8084        :8085
(Java)    (Java)    (Java)      (Python)     (Java)
   │          │          │
   └──────────┴──────────┘
              │
        PostgreSQL / Redis
```

## Services

| Service | Tech | Port | Responsibility |
|---------|------|------|---------------|
| API Gateway | Spring Cloud Gateway | 8080 | Routing, rate limiting, auth filter |
| User Service | Spring Boot + JWT | 8081 | Authentication, roles, user management |
| Vendor Service | Spring Boot | 8082 | Vendor CRUD, risk categories |
| Document Service | Spring Boot + AWS S3 | 8083 | Document upload, metadata, expiry tracking |
| AI Analysis Service | Python FastAPI | 8084 | NLP risk scoring, keyword extraction |
| Notification Service | Spring Boot + Mail | 8085 | Email alerts, expiry reminders |
| Frontend | React + Recharts | 3000 | Dashboard, heatmaps, risk trends |

## Tech Stack

- **Backend**: Java 17, Spring Boot 3, Spring Security, JPA/Hibernate, PostgreSQL
- **AI**: Python 3.11, FastAPI, spaCy, scikit-learn, Celery, Redis
- **Cloud**: AWS S3, AWS RDS, AWS EC2
- **DevOps**: Docker, Docker Compose, GitHub Actions CI/CD
- **Frontend**: React 18, Recharts, Axios, TailwindCSS

## Quick Start

```bash
# Clone and start everything
docker-compose up --build

# Frontend
cd frontend && npm install && npm start
```

## API Documentation

Each service exposes Swagger UI:
- Gateway: http://localhost:8080/swagger-ui.html
- User Service: http://localhost:8081/swagger-ui.html
- Vendor Service: http://localhost:8082/swagger-ui.html
- Document Service: http://localhost:8083/swagger-ui.html
- AI Service: http://localhost:8084/docs

## Default Credentials

```
Admin:     admin@platform.com / admin123
Analyst:   analyst@platform.com / analyst123
Compliance: compliance@platform.com / compliance123
```
