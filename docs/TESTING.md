# Testing checklist

## Automated checks
- Backend: `cd backend && mvn test`
- Frontend JavaScript syntax: `node --check frontend/public/js/api.js` and repeat for other JS files.
- Container integration: `docker compose up --build -d`, then `curl http://localhost:8080/api/health`.

## Manual API checks
```bash
# Register a student
curl -i -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"fullName":"Test Student","email":"test.student@example.com","password":"TestPass123"}'

# Login (copy token from JSON response)
curl -i -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"student@college.test","password":"Student@12345"}'

# Public events
curl -i http://localhost:8080/api/events

# Use token returned by login
curl -i http://localhost:8080/api/registrations/mine \
  -H 'Authorization: Bearer YOUR_TOKEN'
```

## Browser scenarios
1. Home page displays events fetched from the REST API.
2. Search by a title fragment or venue.
3. Register a new student; try the same email again and expect HTTP 409.
4. Log in as student; register for an event; confirm it appears in dashboard.
5. Cancel the registration; confirm it disappears.
6. Log in as admin; create and delete an event.
7. Verify a student token cannot call `/api/admin/events` (HTTP 403).
8. Stop and restart Compose; verify events/users persist in the named volume.

## Troubleshooting
- `docker compose logs -f backend`: Spring Boot errors.
- `docker compose logs -f db`: MySQL startup/schema errors.
- `docker compose ps`: service health and status.
- MySQL health never becomes healthy: check `.env` values and remove the volume only if you are willing to erase demo data (`docker compose down -v`).
- Browser reports API 502: backend may still be starting; inspect backend logs and database health.
- Login returns 401: check email/password and confirm demo seed is enabled for the first disposable run.
- API returns 403: ensure the token is present and its account has the required role.
- Port 8080 already in use: change the left side of `8080:80` in Compose, then browse to that port.
