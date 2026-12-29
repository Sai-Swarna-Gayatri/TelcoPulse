# TelcoPulse – Telecom Subscriber Management System

A Spring Boot-based backend application designed to manage telecom subscribers, user authentication, subscriber profiles, and account lifecycle operations.

TelcoPulse demonstrates backend development using Java 21 and Spring Boot, with a focus on RESTful API development, authentication and authorization, database integration, caching, automated testing, containerization, and CI/CD.

## 🚀 Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 4.1.1 |
| Spring Cloud | 2025.1.6 |
| Security | Spring Security, JWT |
| Database | PostgreSQL |
| Caching | Redis |
| ORM | Spring Data JPA, Hibernate |
| Testing | JUnit 5, Mockito, H2 |
| Code Quality | SonarQube / SonarCloud |
| Build Tool | Maven |
| Containerization | Docker |
| CI/CD | GitHub Actions |
| Version Control | Git, GitHub |
| OTP Authentication | Twilio |

## ✨ Key Features

### 1. User Authentication and Authorization
- Secure authentication using Spring Security.
- JWT-based stateless authentication.
- Access token and refresh token implementation.
- Refresh tokens stored as SHA-256 hashes.
- Role-based access control using USER and ADMIN roles.
- Subscriber ownership validation to prevent unauthorized access.
- OTP-based authentication using Twilio.

### 2. Subscriber Management
- Create and manage telecom subscriber accounts.
- Retrieve subscriber information.
- Manage subscriber account status.
- Enforce business rules for subscriber lifecycle transitions.

### 3. Subscriber Profile Management
- Create and manage subscriber profiles.
- Activate pending subscriber accounts through profile operations.
- Restrict profile deletion based on subscriber account status.
- Enforce subscriber ownership for USER operations.

### 4. Subscriber Lifecycle Management

The application implements the following subscriber statuses:

| Status | Description |
|---|---|
| PENDING | Newly created subscriber awaiting activation |
| ACTIVE | Subscriber account is active |
| SUSPENDED | Subscriber account is temporarily suspended |
| INACTIVE | Subscriber account is inactive |

Business rules are enforced to maintain valid subscriber state transitions.

### 5. Caching
- Redis integration for application caching.
- Cache frequently accessed subscriber information.
- Improve response performance by reducing unnecessary database calls.
- Cache management and eviction strategies.

### 6. Database Management
- PostgreSQL as the primary application database.
- Spring Data JPA and Hibernate for persistence.
- Entity relationships and database constraints.
- H2 database for automated testing.

## 🏗️ Architecture

The application follows a layered architecture to maintain separation of concerns.

```text
                 Client
                   |
                   v
              REST Controllers
                   |
                   v
               Services
                   |
                   v
             Repositories
                   |
                   v
               PostgreSQL
                   |
                   v
                 Redis
```

Additional security components include:
- JWT authentication filter
- Spring Security configuration
- Custom UserDetails implementation
- Role-based authorization
- Subscriber ownership validation

## 🧪 Testing and Code Quality

Testing is implemented using JUnit 5 and Mockito.

- Unit testing of service-layer business logic.
- Controller and integration testing.
- Repository testing using H2.
- Authentication and authorization testing.
- Test coverage monitoring using JaCoCo.
- Static code analysis and quality gates using SonarCloud.

## 🐳 Docker

The application is containerized using Docker.

The Docker implementation includes:
- Multi-stage Docker build.
- Maven-based application build.
- Eclipse Temurin Java 21 runtime image.
- PostgreSQL container.
- Redis container.
- Docker networking for inter-container communication.
- Persistent PostgreSQL volume.

Docker Hub image:

`ssgtraining123/telcopulse:latest`

## ⚙️ CI/CD Pipeline

GitHub Actions is used to automate the build and validation process.

The CI/CD workflow includes:

1. Checkout source code.
2. Configure Java 21.
3. Build the application using Maven.
4. Execute automated tests.
5. Run SonarCloud code analysis.
6. Build the Docker image.
7. Push the Docker image to Docker Hub.

The workflow supports pushes and pull requests targeting the main branch.

## 📋 Prerequisites

Ensure the following are installed:

- Java 21 or later
- Maven
- Docker Desktop
- Git
- PostgreSQL (if running outside Docker)
- Redis (if running outside Docker)

## 🔧 Configuration

Configure the following environment variables before running the application:

| Variable | Description |
|---|---|
| DB_URL | PostgreSQL database connection URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| JWT_TOKEN | Secret key for JWT signing |
| TWILIO_ACCOUNT_SID | Twilio account identifier |
| TWILIO_AUTH_TOKEN | Twilio authentication token |
| TWILIO_VERIFY_SERVICE_SID | Twilio Service Id |

**Important:** Never commit actual credentials, API tokens, or secret keys to GitHub.

## ▶️ Running the Application

### 1. Clone the repository

```bash
git clone https://github.com/Sai-Swarna-Gayatri/TelcoPulse
cd TelcoPulse
```

### 2. Configure environment variables

Provide the required database, JWT, and Twilio configuration through environment variables.

### 3. Build the application

```bash
mvn clean install
```

### 4. Run the application

```bash
mvn spring-boot:run
```

Alternatively, build and run the Docker image using the provided Docker configuration.

## 📌 Future Enhancements

- Expand microservices architecture.
- Integrate Spring Cloud Netflix Eureka for service discovery.
- Implement API Gateway for centralized routing.
- Develop asynchronous communication between services.
- Explore cloud deployment using AWS.
- Enhance monitoring and observability.

## 👩‍💻 Author

**Sai Swarna Gayatri**

Backend Developer | Java | Spring Boot | REST APIs | PostgreSQL | Redis | Docker

---

*TelcoPulse is a hands-on backend engineering project focused on building secure, scalable, and maintainable enterprise-style applications using modern Java technologies.*
