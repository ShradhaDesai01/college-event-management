# Architecture

```mermaid
flowchart LR
 Browser[Student / Admin Browser] -->|HTTPS / HTTP :8080| Nginx[Nginx Frontend Container]
 Nginx -->|/api reverse proxy| API[Spring Boot REST API :8080]
 API -->|JPA / JDBC| DB[(MySQL 8 Database)]
 API --> JWT[JWT + Spring Security]
```

- The browser downloads static HTML/CSS/JavaScript from Nginx.
- Browser requests use the same-origin `/api` path. Nginx proxies these requests to Spring Boot.
- Spring Boot validates inputs, applies role authorization, hashes passwords with BCrypt, and uses Spring Data JPA.
- MySQL stores users, events and registrations. The `mysql_data` Docker volume persists database files.
- The database is on a private Compose network and has no public host port.
