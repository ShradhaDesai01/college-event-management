# College Event Management System with CI/CD

A demonstration-ready full-stack BCA DevOps project:
- Frontend: HTML, CSS, vanilla JavaScript
- Backend: Java 17, Spring Boot 3, Spring Data JPA, Spring Security, JWT
- Database: MySQL 8
- Delivery: GitHub → Jenkins → Docker Hub (optional) → AWS EC2
- Local runtime: Docker Compose

## Quick start (Docker)
1. Install Docker Desktop (Windows/macOS) or Docker Engine + Compose (Linux).
2. Copy `.env.example` to `.env`; change every sample password and secret.
3. Run `docker compose up --build -d`.
4. Open http://localhost:8080
5. API health: http://localhost:8080/api/health (through Nginx proxy).

The Compose setup starts MySQL, Spring Boot and Nginx. MySQL is not published to the host.
The frontend talks to `/api`, and Nginx proxies `/api/` to the backend container.

## Demo accounts
The database initializer creates:
- Admin: `admin@college.test` / `Admin@12345`
- Student: `student@college.test` / `Student@12345`

Change these before any shared or public deployment. The demo seed is controlled by
`APP_SEED_DEMO=true`; set it to `false` outside a disposable demonstration environment.

## Project map
```text
college-event-management/
├── frontend/                 # static website + Nginx reverse proxy
│   ├── Dockerfile
│   ├── nginx.conf
│   └── public/
│       ├── index.html
│       ├── login.html
│       ├── register.html
│       ├── dashboard.html
│       ├── admin.html
│       ├── css/styles.css
│       └── js/{api.js,common.js,home.js,auth.js,dashboard.js,admin.js}
├── backend/                  # Spring Boot REST API
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/college/events/...
├── database/init/            # SQL schema and indexes
├── docker-compose.yml
├── Jenkinsfile
├── .env.example
└── .gitignore
```

## Build in logical stages
The detailed beginner procedure is in `docs/STEP_BY_STEP.md`. Architecture and pipeline diagrams:
- `docs/ARCHITECTURE.md`
- `docs/CI_CD_WORKFLOW.md`
- `docs/TESTING.md`

## Important production notes
This is a teaching/demo baseline, not a security audit. Before production:
- set strong unique secrets and passwords in Jenkins/EC2 environment variables;
- turn off demo seeding and remove demo credentials;
- use HTTPS (for example, Nginx + Let's Encrypt or an AWS load balancer);
- restrict SSH to your IP and expose only 80/443;
- keep MySQL private; back it up; configure monitoring and log rotation;
- use a managed secrets service and a managed database for a higher-availability deployment;
- add rate limiting, email verification, password reset, audit logs and security review.
