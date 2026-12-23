# Job Portal (Spring Boot + JWT + MySQL + React)

## Requirements
- Java 17, Maven (or use your IDE's Maven), MySQL 8, Node.js 18+

## Run the backend
1. Start MySQL. The database `jobportal` is created automatically.
2. Open `backend/src/main/resources/application.properties` and set your MySQL password
   (or set environment variables `DB_USER` and `DB_PASSWORD`).
3. In the `backend` folder run:
       mvn spring-boot:run
   Backend: http://localhost:8080   Swagger UI: http://localhost:8080/swagger-ui.html
4. Run tests: `mvn test`

## Run the frontend
In the `frontend` folder:
    npm install
    npm run dev
Open http://localhost:5173

## Try it
1. Register one RECRUITER and one CANDIDATE.
2. Recruiter: Post job. Candidate: search, open the job, upload a PDF and apply.
3. Recruiter: Dashboard > View applicants > download resume > change status.
4. Candidate: My applications shows the status timeline.

## API summary
| Method | Endpoint | Who |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | Public |
| GET | /api/jobs, /api/jobs/{id} | Public |
| POST/GET | /api/recruiter/jobs | Recruiter |
| PUT | /api/recruiter/jobs/{id} | Recruiter |
| PATCH | /api/recruiter/jobs/{id}/close | Recruiter |
| GET | /api/recruiter/jobs/{id}/applications | Recruiter |
| GET | /api/recruiter/applications/{id}/resume | Recruiter |
| PATCH | /api/recruiter/applications/{id}/status | Recruiter |
| POST | /api/candidate/jobs/{id}/apply (multipart) | Candidate |
| GET | /api/candidate/applications | Candidate |
