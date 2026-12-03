# AI Resume Analyzer – Backend

A Spring Boot REST API for analyzing resumes, checking ATS compatibility, matching resumes with job descriptions, and managing user-specific resume data.

## Technologies Used

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- MySQL
- JWT Authentication
- Maven
- Jakarta Bean Validation
- JUnit

## Features

- User registration and login
- JWT-based authentication
- Resume analysis and skill extraction
- ATS score checking
- Job description matching
- Resume improvement suggestions
- Job recommendations
- Skill gap analysis
- Resume version comparison
- Resume history and analytics
- Professional resume builder support
- PDF file validation
- User-specific data access and authorization
- Input validation and centralized exception handling

## Prerequisites

- Java 21
- MySQL
- Maven (or the included Maven Wrapper)

## Local Setup

### 1. Clone the repository

```bash
git clone YOUR_BACKEND_GITHUB_REPOSITORY_URL
cd ai-resume-backend
```

Replace the placeholder with your actual GitHub repository URL.

### 2. Configure MySQL

Create the database:

```sql
CREATE DATABASE ai_resume_db;
```

### 3. Configure environment variables

Set the following environment variables according to your application configuration:

- `DB_PASSWORD`
- `JWT_SECRET`
- `CORS_ALLOWED_ORIGINS`

Use the appropriate database username and other settings configured in `application.properties`.

Never commit actual passwords or JWT secrets.

### 4. Run the application

Windows:

```bash
.\mvnw.cmd spring-boot:run
```

Git Bash / Linux / macOS:

```bash
./mvnw spring-boot:run
```

Backend runs at:

`http://localhost:8080`

### 5. Test the backend

Open:

`http://localhost:8080/api/test`

## Testing

Windows:

```bash
.\mvnw.cmd test
```

Git Bash / Linux / macOS:

```bash
./mvnw test
```

## Security

- JWT-based authentication
- Password hashing
- User-specific resource access
- Request validation
- PDF file validation
- Configurable CORS origins
- Centralized exception handling
- Security response headers

## Project Structure

```text
ai-resume-backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Frontend

The frontend is maintained in a separate repository.

## Author

Mahesh Ponduru
