# Beginner-friendly build and deployment procedure

## Stage 0 — Understand the system and prepare tools

Install:
1. JDK 17 (verify `java -version`).
2. Maven 3.9+ (verify `mvn -version`) if building the backend outside Docker.
3. Git (verify `git --version`).
4. Docker Desktop or Docker Engine + Docker Compose v2 (verify `docker --version` and `docker compose version`).
5. VS Code or IntelliJ IDEA.
6. A GitHub account. Later: a Jenkins server, Docker Hub account (optional), and AWS account.

Open the project folder in your editor. The diagrams in `ARCHITECTURE.md` and `CI_CD_WORKFLOW.md`
show how requests and deployment move through the system.

## Stage 1 — Run and understand the frontend

Files:
- `frontend/public/index.html`: home page and event list container.
- `login.html`, `register.html`: authentication forms.
- `dashboard.html`: student's registrations.
- `admin.html`: administrator event form and event list.
- `css/styles.css`: responsive layout.
- `js/api.js`: one shared HTTP client and API base path.
- `js/home.js`, `auth.js`, `dashboard.js`, `admin.js`: page behavior.

The pages are deliberately connected to APIs. The event cards are not a hardcoded JavaScript array.
They are rendered from the JSON returned by `GET /api/events`.

To preview just the static pages, you can run a local static server from `frontend/public`:
```bash
python -m http.server 5500
```
Open `http://localhost:5500`. At this stage the API is not running yet, so the event area
will show a connection error. That is expected. Stop the server with Ctrl+C.

For a separately hosted frontend, define `window.API_BASE_URL` before `js/api.js` in each HTML
page, for example `/api` when a reverse proxy is configured. For local static server testing
against a backend on port 8081, add this script before `api.js`:
```html
<script>window.API_BASE_URL = "http://localhost:8081/api";</script>
```
Then configure backend CORS to allow `http://localhost:5500` (the included demo CORS mapping
is permissive; narrow it to exact trusted origins before production). In the Compose deployment,
do not set a different origin: Nginx and `/api` keep requests same-origin.

## Stage 2 — Create and initialize the MySQL database

The schema is `database/init/01-schema.sql`. It creates:
- `users`: student/admin identity, unique email, BCrypt password hash, role.
- `events`: event title, description, date/time, venue, optional image URL and capacity.
- `registrations`: join table linking one student to one event; unique `(user_id,event_id)` prevents duplicate bookings.

Primary keys identify records. Foreign keys prevent registrations referring to deleted/nonexistent users or events.
Indexes speed up common event/date/user lookups. The SQL script is mounted into MySQL's initialization
directory and is run when the database volume is first created.

Do not put real passwords in SQL. App passwords are hashed by Spring Security before being saved.
Do not publish port 3306 to the internet.

## Stage 3 — Build and run the Spring Boot backend

Important backend files:
- `pom.xml`: dependencies and Java version.
- `CollegeEventApplication.java`: application entry point.
- `model/`: JPA entities mapped to tables.
- `repo/`: Spring Data repository interfaces.
- `dto/`: validated request objects.
- `service/`: business rules.
- `controller/`: REST endpoints.
- `security/`: JWT generation and request filter.
- `config/`: Spring Security, CORS and demo seed configuration.

The app uses environment variables for DB connection and JWT secret. It does not read credentials from
frontend files. `ddl-auto: validate` means the SQL schema must exist and match the entities.

For the easiest first run, start all services in Stage 5. To run Spring Boot directly on your computer,
first start a MySQL 8 server, create the schema by executing `database/init/01-schema.sql`, then set:
```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/college_events'
export SPRING_DATASOURCE_USERNAME='college_app'
export SPRING_DATASOURCE_PASSWORD='your-db-password'
export JWT_SECRET='a-long-random-secret-at-least-32-bytes-long'
export APP_SEED_DEMO=true
cd backend
mvn spring-boot:run
```
Windows PowerShell uses `$env:NAME="value"` instead of `export`.
Verify `http://localhost:8080/api/health` returns `{"status":"UP"}`.

### API reference

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/api/health` | Public | Health status |
| POST | `/api/auth/register` | Public | Create student |
| POST | `/api/auth/login` | Public | Login and receive JWT |
| GET | `/api/events` | Public | List events; optional `?q=keyword` |
| GET | `/api/events/{id}` | Public | Event details |
| GET | `/api/registrations/mine` | Student | Current student's bookings |
| POST | `/api/registrations/{eventId}` | Student | Register for event |
| DELETE | `/api/registrations/{eventId}` | Student | Cancel registration |
| POST | `/api/admin/events` | Admin | Create event |
| PUT | `/api/admin/events/{id}` | Admin | Update event |
| DELETE | `/api/admin/events/{id}` | Admin | Delete event |

Login/register returns a signed JWT. The frontend stores it in localStorage and sends
`Authorization: Bearer <token>` on protected requests. For a production system, consider
an HttpOnly secure cookie or a carefully designed token lifecycle; localStorage is convenient
for a classroom demonstration but exposed to successful XSS.

### Request examples
```json
{"fullName":"Asha Rao","email":"asha@example.com","password":"StrongPass123"}
```
```json
{"title":"Robotics Workshop","description":"Hands-on robotics session","eventDate":"2026-12-10T10:00:00","venue":"Lab 2","imageUrl":"","capacity":80}
```

## Stage 4 — Connect and test frontend + backend

The frontend calls `apiRequest()` in `js/api.js`. It:
1. prefixes a route with `API_BASE_URL`;
2. adds JSON content type;
3. adds the JWT header when a token exists;
4. parses JSON responses;
5. throws a readable error when HTTP status is not successful.

The home page calls `GET /api/events`, search adds `?q=`, login/register post JSON,
the dashboard calls `/api/registrations/mine`, and admin form posts to `/api/admin/events`.

Test in this order:
1. Health endpoint.
2. Public events endpoint.
3. Student registration and login.
4. Student booking and cancellation.
5. Admin login and event CRUD.
6. Role restrictions (student cannot manage events).

Use the curl commands in `TESTING.md` or Postman. Browser developer tools → Network shows request URL,
status code and response JSON. Never place database credentials or JWT signing secret in JavaScript.

## Stage 5 — Run all components with Docker Compose

At project root:
```bash
cp .env.example .env
```
Edit `.env`. Use long random values for all passwords and `JWT_SECRET` (at least 32 bytes).
For a disposable first demonstration, leave `APP_SEED_DEMO=true`; change demo passwords first.
Then:
```bash
docker compose config
docker compose up --build -d
docker compose ps
docker compose logs -f backend
```
Open `http://localhost:8080`. The web container listens on host port 8080. Nginx serves static files
and forwards `/api/` to `backend:8080` over the private Compose network. MySQL is not exposed on
the host. The named volume `mysql_data` keeps data when containers are recreated.

Useful commands:
```bash
docker compose logs -f
docker compose logs -f db
docker compose exec db mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"
docker compose down                 # stop and remove containers/network; keep data
docker compose up -d                # start again
docker compose down -v              # DANGER: also deletes the database volume/data
docker image ls
docker compose ps
```

## Stage 6 — Git and GitHub

Create a new empty GitHub repository named `college-event-management` (do not initialize it with
a README if this project already has one). From the project root:
```bash
git init
git add .
git status
git commit -m "Initial college event management application"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/college-event-management.git
git push -u origin main
```
Replace `YOUR_USERNAME`. GitHub may prompt you to authenticate through a browser/token.
Never commit `.env`, private keys, AWS credentials, database passwords or JWT secrets.
`.gitignore` excludes `.env` and build output. If a secret was committed, deleting it in a later
commit is not enough: rotate/revoke the secret immediately and clean repository history if needed.

Branch workflow:
```bash
git switch -c feature/event-search
# edit and test
git add .
git commit -m "Add event search"
git push -u origin feature/event-search
```
Open a Pull Request on GitHub, review it, then merge to `main`. Protect `main` in
Repository Settings → Branches / Rulesets: require pull requests and passing checks.

## Stage 7 — Jenkins CI/CD

### Jenkins prerequisites
Use a Jenkins LTS controller with:
- Pipeline, Git and GitHub integration plugins;
- a Linux build agent with Git, Docker CLI/daemon, Java 17 and Maven (or let Docker build Maven);
- network access to GitHub, Docker registry and EC2 over SSH.

Do not run an internet-exposed Jenkins controller with default settings. Restrict its access,
use a strong admin account, keep plugins updated, and do not expose its port publicly.

### Jenkins credentials
In Manage Jenkins → Credentials → System → Global credentials, add:
- `dockerhub-creds` (Username with password): Docker Hub username and access token, only if pushing images.
- `ec2-ssh-key` (SSH Username with private key): username `ubuntu` or `ec2-user`, private key for EC2.
- GitHub credential if the repository is private.

Set Jenkins job parameters/environment:
- `DOCKERHUB_USER`: Docker Hub namespace.
- `EC2_HOST`: EC2 public DNS name or static IP.
- `EC2_USER`: `ubuntu` for Ubuntu AMI, `ec2-user` for Amazon Linux.
- `APP_DIR`: `/opt/college-event-management`.
- `GIT_REPO`: repository clone URL.
The Jenkinsfile uses credential IDs; change them if your Jenkins credential IDs differ.

### Pipeline job + webhook
1. Jenkins → New Item → Pipeline → name `college-event-management-pipeline`.
2. Under Build Triggers, enable “GitHub hook trigger for GITScm polling”.
3. Pipeline definition: “Pipeline script from SCM”, Git, repository URL, branch `*/main`, script path `Jenkinsfile`.
4. In GitHub repository Settings → Webhooks → Add webhook:
   `http://YOUR_JENKINS_HOST/github-webhook/`, content type `application/json`.
   Prefer HTTPS and a webhook secret in a hardened environment. Do not expose Jenkins admin pages publicly.
5. Push a commit to `main` and watch Jenkins build stages.

The pipeline runs Maven tests, JavaScript syntax checks and Docker image builds before deployment.
Deployment is skipped if an earlier stage fails. Image publishing is optional and requires Docker Hub
credentials. See the root `Jenkinsfile` and adjust credential IDs/host values for your environment.

## Stage 8 — Deploy to AWS EC2

### Create the EC2 server
1. AWS Console → EC2 → Launch instance.
2. Choose Ubuntu Server 24.04 LTS (or Amazon Linux 2023).
3. For a classroom demo, choose a small instance with at least 2 GB RAM if available; Java + MySQL
   can be memory hungry. Check current AWS pricing and free-tier eligibility in your account/region.
4. Create/select a key pair and download its `.pem` file. Keep it private.
5. Security group inbound rules:
   - SSH TCP 22: **your current public IP only**.
   - HTTP TCP 80: `0.0.0.0/0` (and `::/0` if IPv6 enabled).
   - HTTPS TCP 443: `0.0.0.0/0` (when TLS is configured).
   - Do not add 3306 (MySQL) or 8080 (application internal port) or 8081 (Jenkins) to public rules.
6. Launch and note the public IPv4 DNS/IP. An Elastic IP avoids address changes but may incur charges.

### Install Docker on Ubuntu
SSH from your machine:
```bash
chmod 400 college-key.pem
ssh -i college-key.pem ubuntu@EC2_PUBLIC_DNS
```
On the instance:
```bash
sudo apt-get update
sudo apt-get install -y docker.io docker-compose-v2 git
sudo systemctl enable --now docker
sudo usermod -aG docker ubuntu
exit
```
Reconnect so group membership applies. Verify `docker --version` and `docker compose version`.
For Amazon Linux, use the distribution's Docker installation instructions and `sudo usermod -aG docker ec2-user`.

### Prepare deployment directory and environment
Create `/opt/college-event-management` and ensure the SSH user can write it:
```bash
sudo mkdir -p /opt/college-event-management
sudo chown ubuntu:ubuntu /opt/college-event-management
```
Create a production `.env` in that directory using a secure editor. Set strong unique values,
`APP_SEED_DEMO=false`, and the same variable names shown in `.env.example`. Do not commit or print it.
The Jenkins deploy step copies Compose and source/config files; `.env` remains on EC2.

### Jenkins → EC2 SSH
Install the EC2 SSH private key as Jenkins credential `ec2-ssh-key`. Add the Jenkins agent's public
key to the EC2 user's `~/.ssh/authorized_keys` if using a dedicated deploy key. Test SSH from the
Jenkins agent. Restrict the EC2 SSH security group source to the Jenkins agent's fixed egress IP
and your admin IP, not the whole internet.

### Deployment and public access
The Jenkinsfile copies the Compose file and project sources, then runs `docker compose up -d --build`
on EC2 and polls `http://127.0.0.1:8080/api/health`. In the provided Compose file the app binds
host port 8080. For public access, either:
- change Compose frontend mapping to `80:80`, then allow HTTP 80; or
- install a host reverse proxy that listens on 80/443 and proxies to `127.0.0.1:8080`.

The supplied Jenkinsfile uses host port 8080 for its health check. The simplest classroom setup is
to change the frontend port mapping from `8080:80` to `80:80` after testing locally, and update
the health check to `http://127.0.0.1/api/health`. Do not expose port 8080 publicly if you can avoid it.

### Domain and HTTPS (optional)
Buy/use a domain, create an A record pointing to the EC2 Elastic IP, then configure HTTPS with
Nginx and Let's Encrypt Certbot, or place an AWS Application Load Balancer with an ACM certificate
in front. Renew certificates automatically. Redirect HTTP to HTTPS. Keep the database private.

## Stage 9 — Final demonstration sequence

1. Show the architecture diagram.
2. Open home page; show event list from database and search.
3. Register a student and log in.
4. Register for an event; show student dashboard; cancel.
5. Log in as admin; create an event; delete it.
6. Show MySQL tables and explain foreign keys/unique constraint.
7. Show Docker containers and named volume.
8. Push a small code change to GitHub.
9. Show Jenkins webhook-triggered build stages and health check.
10. Open the deployed EC2 URL.

## Limitations to mention honestly in the BCA viva
- This is a single EC2 demonstration deployment, not a highly available production architecture.
- JWT is stored in localStorage for simplicity; HttpOnly cookies and CSRF strategy need a production design.
- The registration capacity check is simple; high concurrency would need database locking/atomic capacity enforcement.
- Demo data seeding must be disabled in production.
- Add integration tests, rate limiting, email verification, password reset, audit logs, backups and observability before real campus use.
