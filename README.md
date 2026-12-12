# MANA PROBLEM
### A Citizen-Centric Digital Governance, Public Service & Accountability Platform

**Building a more transparent, accessible, and accountable public service experience through technology.**

MANA PROBLEM is a full-stack digital governance platform concept designed to streamline public grievance management, improve departmental coordination, and bring greater transparency to public service delivery.

The platform provides a structured digital workflow through which citizens can submit grievances, track their progress, and receive status updates. On the administrative side, it supports grievance assignment, employee coordination, service-level monitoring, escalation workflows, and centralized dashboards.

The project focuses on connecting citizen needs with structured administrative processes through a scalable web-based application.

---

## Key Highlights

- **Citizen-Centric Grievance Management** – Structured grievance submission, tracking, and status visibility.
- **Departmental Coordination** – Organizes departments, employees, and grievance assignments.
- **Accountability Workflow** – Supports grievance status history, SLA monitoring, and escalation processes.
- **Public Service Management** – Provides a structured workflow for public service requests.
- **Role-Based Access** – Supports different application roles and controlled access to administrative functions.
- **Administrative Dashboards** – Organizes operational information for monitoring and management.
- **Geographic Administration** – Supports administrative geographical structures such as districts, mandals, villages, and wards.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, JavaScript, HTML5, CSS3 |
| Frontend Tooling | Vite, npm |
| Backend | Java, Spring Boot |
| API Development | RESTful APIs |
| Persistence | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT Authentication |
| Database | MySQL |
| Version Control | Git, GitHub |

## System Architecture

The application follows a frontend-backend architecture:

```text
       CITIZEN / ADMIN / EMPLOYEE
                  |
                  v
          REACT FRONTEND
                  |
                  v
             REST APIs
                  |
                  v
       SPRING BOOT BACKEND
                  |
          +-------+-------+
          |       |       |
          v       v       v
       SECURITY SERVICES JPA
                          |
                          v
                       MYSQL
```

The React frontend communicates with the Spring Boot backend through REST APIs. Spring Data JPA handles database persistence, while Spring Security and JWT-based authentication support application security.

## Core Functional Modules

### 1. Citizen Management
- Citizen registration and management.
- Citizen grievance submission.
- Personal grievance tracking.

### 2. Grievance Management
- Grievance creation and management.
- Grievance status tracking.
- Grievance assignment and reassignment.
- Grievance history and feedback.
- Supporting attachment management.

### 3. Department & Employee Management
- Department administration.
- Employee profile management.
- Department and employee assignments.
- Employee workload and availability management.
- Administrative hierarchy support.

### 4. Escalation & SLA Management
- Configurable service timelines.
- SLA monitoring.
- Escalation workflow support.
- Grievance status and assignment history.

### 5. Public Service Requests
- Public service catalog management.
- Service request submission and tracking.
- Document requirement management.
- Request assignment and approval workflows.
- Service request SLA monitoring.

### 6. Notifications & Dashboards
- Application notifications.
- Administrative dashboards.
- Grievance and service monitoring.
- Operational statistics and reporting.

### 7. Geographic & Government Office Administration
- State, district, and mandal management.
- Village and ward administration.
- Constituency and local body mapping.
- Government office and department mapping.

## Project Structure

```text
MANA-PROBLEM/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/manaproblem/backend/
│   │   │   │       ├── bo/
│   │   │   │       ├── config/
│   │   │   │       ├── controller/
│   │   │   │       ├── exception/
│   │   │   │       ├── repository/
│   │   │   │       ├── security/
│   │   │   │       ├── service/
│   │   │   │       └── vo/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── css/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── assets/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

Install the following before running the application:

- Java Development Kit (JDK)
- Node.js and npm
- MySQL Server
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/JaswanthGanji/mana-problem.git
cd mana-problem
```

### 2. Backend Setup

Navigate to the backend directory:

```bash
cd backend
```

Configure your local database connection and application properties using the provided example configuration as a reference.

Run the Spring Boot application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

For Linux/macOS:

```bash
./mvnw spring-boot:run
```

### 3. Frontend Setup

Open another terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

Open the local URL displayed by Vite in your browser.

## Security & Configuration

Security and configuration are important parts of the project.

- Database credentials are maintained in local configuration.
- JWT secrets must be configured securely.
- Sensitive application properties are excluded from version control.
- Example configuration is provided without actual credentials.
- Access to administrative functionality is designed around application roles.

**Never commit real passwords, database credentials, JWT secrets, API keys, or private user data.**

## Engineering Focus

This project provides practical exposure to:

- Full-stack application development.
- Building REST APIs using Java and Spring Boot.
- Frontend development using React.js.
- Database integration using MySQL and Spring Data JPA.
- Authentication and authorization concepts.
- Modular backend organization.
- Entity relationships and data persistence.
- Administrative workflows and business logic.
- Grievance lifecycle and SLA-based workflow design.

## Project Status

**Status: Under Active Development**

MANA PROBLEM is an independently developed project concept. Features and workflows are being developed and refined. It is not an officially approved or deployed government platform.

## Future Enhancements

- Comprehensive automated testing.
- Enhanced reporting and analytics.
- Improved accessibility and multilingual support.
- Production deployment and monitoring.
- Further security and performance improvements.

## Author

**Jaswanth**

Software Engineer | Java | Spring Boot | React.js | MySQL

GitHub: [JaswanthGanji](https://github.com/JaswanthGanji)

Project Repository: [MANA PROBLEM](https://github.com/JaswanthGanji/mana-problem)

---

*Designed and developed as a technology initiative exploring transparent grievance management, structured public service workflows, and digital accountability.*
