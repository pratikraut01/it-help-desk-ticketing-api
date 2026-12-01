# IT Help Desk Ticketing API

Spring Boot REST API for IT Help Desk ticketing with JWT security, role-based access, SLA deadlines and optimized queries.

## Features

- **3 Roles**: USER, AGENT, ADMIN (Spring Security + JWT + BCrypt)
- **Ownership checks**: Users can only access their own tickets; Agents/Admins have broader access
- **Proper HTTP status codes**: 400 (bad input), 403 (wrong role), 404 (missing), 409 (double assignment)
- **SLA deadlines** by priority: HIGH=4h, MEDIUM=24h, LOW=72h
- **3-table schema**: User, Ticket, Comment
- **JOIN FETCH** optimization: ticket list with comments loaded in 1 query instead of N+1

## Tech Stack

- Java 17
- Spring Boot 3.3
- Spring Security + JWT (jjwt)
- Spring Data JPA
- H2 (in-memory, ready for MySQL)
- Lombok

## Run in IntelliJ

1. Open the project (folder with `pom.xml`)
2. Set JDK 17+
3. Run `HelpDeskApplication`
4. H2 console: http://localhost:8080/h2-console  
   JDBC: `jdbc:h2:mem:helpdesk` | User: `sa`

## Sample Flow

### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"pass123","role":"USER"}'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"pass123"}'
```

### Create ticket (with JWT)
```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Laptop not booting","description":"Black screen","priority":"HIGH"}'
```

### List tickets (JOIN FETCH)
```bash
curl http://localhost:8080/api/tickets \
  -H "Authorization: Bearer <token>"
```

## Roles & Permissions

| Action              | USER | AGENT | ADMIN |
|---------------------|------|-------|-------|
| Create own ticket   | Yes  | Yes   | Yes   |
| View own tickets    | Yes  | Yes   | Yes   |
| View all tickets    | No   | Yes   | Yes   |
| Assign ticket       | No   | Yes   | Yes   |
| Update status       | No   | Yes   | Yes   |
| Delete ticket       | No   | No    | Yes   |

## SLA

- HIGH → 4 hours
- MEDIUM → 24 hours
- LOW → 72 hours

Deadline is set automatically on ticket creation.
