# MANA PROBLEM

**A Citizen-Centric Digital Governance, Public Service and Accountability Platform**

## Project Overview

MANA PROBLEM is a full-stack digital governance platform concept designed to support structured public grievance management, grievance tracking, departmental accountability, and public service request management.

The platform aims to provide citizens with a transparent way to submit and track grievances while helping administrative teams manage assignments, service timelines, and grievance resolution workflows.

## Technology Stack

### Frontend
- React.js
- JavaScript
- HTML5
- CSS3
- Vite

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- REST APIs
- JWT Authentication

### Database
- MySQL

## Core Modules

- Citizen Management
- Grievance Management
- Department Management
- Employee Management
- Grievance Assignment
- Grievance Status Tracking
- Escalation and SLA Management
- Notifications
- Dashboard and Reporting
- Public Service Requests
- Government Office and Geographic Administration

## Project Structure

```text
MANA PROBLEM/
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
├── .gitignore
└── README.md
```

## Running the Project

### Backend

1. Configure your local database and application settings.
2. Open the backend directory.
3. Run:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

### Frontend

1. Open the frontend directory.
2. Install dependencies:

```bash
npm install
```

3. Start the development server:

```bash
npm run dev
```

## Configuration

Database credentials, JWT secrets, and other environment-specific settings must be configured locally.

Do not commit passwords, API keys, JWT secrets, or private configuration files.

## Project Status

Currently under development.

## Author

Jaswanth