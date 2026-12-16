# SmartBudget

**A full-stack personal finance and shared expense management application.**

SmartBudget is a web application designed to help individuals manage their personal finances and groups track shared project expenses. It supports income and expense tracking, project-based expense splitting, invitations, and settlement management.

## Features

### Personal Finance
- User registration and login
- JWT-based authentication
- Track personal income and expenses
- Organize transactions by category
- Dashboard for financial summaries
<img width="1920" height="919" alt="b64e4c049692e88080cba8621436d685" src="https://github.com/user-attachments/assets/b12d7d00-6457-40dc-b168-46c71e834abb" />

<img width="1920" height="919" alt="469118f09f580c579ba7e9cc7e0c4b2f" src="https://github.com/user-attachments/assets/587bb845-12c3-4f9b-a4c8-a2019c404c35" />


### Shared Projects
- Create, update, and manage projects
- Invite other users to join projects
- View received and sent invitations
- Accept or decline project invitations
- Manage project members
- Track shared project expenses
<img width="1920" height="919" alt="8ec242efd90ef8b1ae459363c7df11a4" src="https://github.com/user-attachments/assets/1bb09112-aace-400e-afd0-413a4c6f100d" />

### Expense Splitting
- Select participants for each shared expense
- Automatically split expenses equally
- Track who paid and each participant's share
- Support project-level expense management

### Security
- Password hashing with BCrypt
- JWT authentication
- Protected API endpoints
- Authorization checks for project access

## Tech Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| Frontend | Vue 3, TypeScript, Vite |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Database Migrations | Flyway |
| Authentication | Spring Security, JWT, BCrypt |
| HTTP Client | Axios |
| State Management | Pinia |
| Routing | Vue Router |
| API Documentation | Springdoc OpenAPI / Swagger |
| Frontend Testing | Vitest, Vue Test Utils, jsdom |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |

## Architecture

The application follows a client-server architecture.

```text
Vue 3 + TypeScript
        |
        | HTTP / REST API
        | JWT Authentication
        v
Spring Boot Backend
        |
        +-- Controllers
        +-- Services
        +-- Repositories
        +-- Spring Security
        +-- Flyway
        |
        v
   PostgreSQL
```

## Database

The database is managed with Flyway migrations.

Core entities include:

- Users
- Projects
- Project Members
- Categories
- Transactions
- Transaction Splits
- Settlements
- Project Invitations

Financial transactions are separated into personal and project-related records. Shared expenses are associated with participants through transaction splits.

## Getting Started

### Prerequisites

Make sure you have installed:

- Java 21
- Maven (or use the included Maven Wrapper)
- Node.js and npm
- PostgreSQL

### 1. Clone the repository

```bash
git clone https://github.com/TianaZhangXiaolu/SmartBudget.git
cd SmartBudget
```

### 2. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE smart_budget;
```

Configure the required environment variables before starting the backend:

```text
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```

Do not commit real credentials or secrets to GitHub.

### 3. Start the Backend

Navigate to the backend directory:

```bash
cd backend
```

Run the application using the Maven Wrapper:

```bash
.\mvnw.cmd spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

Flyway automatically applies database migrations during application startup.

### 4. Start the Frontend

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

The frontend is available at:

```text
http://localhost:5173
```

## API Documentation

Swagger UI is available after starting the backend:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## Testing

### Backend

Run backend tests with:

```bash
.\mvnw.cmd test
```

### Frontend

Run frontend unit tests once:

```bash
npm run test:unit:run
```

Run frontend tests in watch mode:

```bash
npm run test:unit
```

## Project Status

SmartBudget is an ongoing full-stack development project.

The backend includes authentication, project management, transaction management, invitation handling, database migrations, and security integration.

The Vue frontend includes authentication pages, a personal finance dashboard, project management, invitation management, and project detail views.

Further improvements may include:

- Email notifications for project invitations
- More comprehensive frontend component and integration tests
- Additional financial reports and visualizations
- Production deployment and CI/CD

## License

This project is currently developed as a personal portfolio project.
