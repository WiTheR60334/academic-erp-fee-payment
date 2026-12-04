# Academic ERP — Student Fee Payment (Use Case 6.1)

An individual mini-project for **CSE513B — Enterprise Software Development**. This application implements **Accounts Use Case 6.1: Student Fee Payment** from the Academic ERP use-case specification.

> Allow a student to sign in, view the fee bills assigned to them, pay a bill in multiple instalments, and track each instalment against the total amount due.

The project also includes the Accounts Admin fee-bill management functions that support the end-to-end demonstration of Use Case 6.1. These additional functions align with the broader fee-details workflow in Use Case 6.2; the primary allocated functionality remains student fee payment.

## Live application

| Component | URL |
|---|---|
| React frontend | <https://academic-erp-fee-payment-web.onrender.com/> |
| Spring Boot backend | <https://academic-erp-fee-payment-api.onrender.com> |
| GitHub repository | <https://github.com/WiTheR60334/academic-erp-fee-payment> |

The backend is hosted on Render and uses a TiDB Cloud Starter database through its MySQL-compatible protocol. The frontend is deployed as a Render Static Site.

## Technology stack

- **Frontend:** React 18, Vite, Axios, React Router
- **Backend:** Java 17, Spring Boot 3.3.4, Spring Web, Spring Security, Spring OAuth2 Client, Spring Data JPA, Bean Validation
- **Authentication:** Google OAuth 2.0 sign-in followed by backend-issued JWT authentication
- **Database:** TiDB Cloud Starter in production (MySQL-compatible); MariaDB/MySQL-compatible database for local development
- **Build tools:** Maven and npm
- **Deployment:** Render Static Site (frontend), Render Docker Web Service (backend), TiDB Cloud Starter (database)

## Project structure

```text
fee-payment-project/
├── backend/                 Spring Boot application and Dockerfile
├── frontend/                React + Vite application
├── database/
│   ├── create_fee_payment.sql
│   ├── alter_fee_payment.sql
│   └── insert_fee_payment.sql
├── docs/
│   ├── Database_Design_Document.pdf
│   ├── class_diagram.png
│   └── er_diagram.png
├── .gitignore
└── README.md
```

## Scope and functionality

### Student — Use Case 6.1

- Sign in using the Google account registered for the student record.
- View the student's assigned fee bills, amount paid, outstanding balance, due date and payment status.
- Pay a bill in one or multiple instalments.
- View payment/instalment history for the student's bills.
- The backend checks bill ownership and the outstanding amount before recording a payment.

### Accounts Admin — supporting fee management

- Sign in using a separately allow-listed Google account.
- View all fee bills and individual bill details.
- Create, update and delete fee bills, subject to business rules.
- View and mark overdue bills.

### Payment processing note

Payments are **simulated for academic demonstration**. A successful payment creates a payment record and updates the bill balance; no real money is transferred and no payment gateway is integrated.

## Architecture and authentication

```text
Browser (React)
    │ HTTPS / JSON API / Bearer JWT
    ▼
Spring Boot REST API
    │ Spring Security + JWT filter + role checks
    ▼
TiDB Cloud (MySQL-compatible protocol)
```

1. The frontend sends the user to the backend's `/oauth2/authorization/google` endpoint.
2. Google authenticates the user and returns to the backend OAuth callback.
3. The backend matches the Google email against the `student` table or the configured `ADMIN_EMAILS` allow-list. An unknown email is rejected.
4. On successful authentication, the backend provisions the `app_user` record on first login, issues a JWT and redirects to the frontend callback URL with the token.
5. The frontend stores the JWT in browser local storage and sends it as a `Bearer` token on API requests.
6. Spring Security enforces the `ADMIN` and `STUDENT` roles on the server. The frontend does not choose the user's role.

A student Google email must match the email stored in that student's `student.email` record. Admin accounts are provisioned from `ADMIN_EMAILS` on first successful login; an Admin row does not need to be manually inserted into `app_user`.

## Database design

The module uses four core tables in the `academic_erp_fees` database:

| Table | Purpose | Main relationship |
|---|---|---|
| `student` | Student identity and roll number | One student can have multiple fee bills |
| `app_user` | Google-authenticated application identity and role | A student user may link to a `student` record; an Admin has no student roll number |
| `fee_bill` | Fee amount, amount paid, due date and status for one student | Each bill references one student |
| `payment` | One successful or failed instalment transaction | Each payment references one fee bill; a bill can have multiple payments |

The bill balance is represented by `total_amount - amount_paid`. Each instalment is retained as a separate `payment` row. Primary keys, foreign keys, unique email/transaction-reference indexes and application-level validations support data integrity.

The database design and diagrams are maintained separately under `docs/` and as the standalone Database Design PDF supplied with the submission. The scripts are separated into create, alter and insert stages as required by the project deliverables.

### Database setup (local development)

Use a local MariaDB/MySQL-compatible server. From the repository root, run the scripts **once each and in this order** using a database account with permission to create/alter the database and tables:

```bash
mysql -u root -p < database/create_fee_payment.sql
mysql -u root -p < database/alter_fee_payment.sql
mysql -u root -p < database/insert_fee_payment.sql
```

The scripts create/use the `academic_erp_fees` database and its four tables, then insert sample students, bills and instalment records. The student emails in `database/insert_fee_payment.sql` must be real accounts that the demo students can use to sign in with Google. Each email must match the corresponding `student.email` value exactly (case-insensitive matching is used by the application).

**Do not rerun the insert script on an already-seeded database.** It is demo seed data, not an idempotent migration. If importing into TiDB Cloud using its SQL Editor, execute statements in manageable batches and verify the table/row counts before running inserts again.

For local application access, configure a non-root database user with privileges on `academic_erp_fees`; the backend should not connect as the MariaDB/MySQL root account.

## Local development setup

### Prerequisites

- Java 17 or later
- Maven 3.9 or compatible
- Node.js and npm
- MariaDB/MySQL-compatible database
- Google OAuth 2.0 Web application credentials

### 1. Configure backend environment variables

Set these variables in the shell before starting the backend. Use your own credentials; never commit secrets to GitHub.

```bash
export DB_USERNAME='your_database_user'
export DB_PASSWORD='your_database_password'
export GOOGLE_CLIENT_ID='your-google-oauth-client-id'
export GOOGLE_CLIENT_SECRET='your-google-oauth-client-secret'
export ADMIN_EMAILS='your.accounts.admin@gmail.com'
export JWT_SECRET="$(openssl rand -base64 48)"
export FRONTEND_BASE_URL='http://localhost:5173'
export FRONTEND_REDIRECT_URL='http://localhost:5173/oauth/callback'
```

For local MariaDB, set the Hibernate dialect if automatic detection does not select it:

```bash
export SPRING_JPA_DATABASE_PLATFORM='org.hibernate.dialect.MariaDBDialect'
```

The default local backend port is `8080`. The datasource URL defaults to the local `academic_erp_fees` database in `backend/src/main/resources/application.yml`.

### 2. Start the backend

```bash
cd backend
mvn spring-boot:run
```

The API runs at <http://localhost:8080>.

### 3. Configure and start the frontend

From a second terminal:

```bash
cd frontend
cp .env.example .env
```

Ensure `frontend/.env` contains the local API URL:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Then install dependencies and start Vite:

```bash
npm ci
npm run dev
```

The frontend runs at <http://localhost:5173>.

## Google OAuth configuration

Create or use a Google OAuth 2.0 Client ID with application type **Web application**. Register both local and production callback URLs as Authorized redirect URIs:

```text
http://localhost:8080/login/oauth2/code/google
https://academic-erp-fee-payment-api.onrender.com/login/oauth2/code/google
```

The frontend origins are:

```text
http://localhost:5173
https://academic-erp-fee-payment-web.onrender.com
```

Keep the Client ID and Client Secret in backend environment variables only. Do not put the Google Client Secret, database password or JWT secret in a `VITE_` variable or frontend file.

## Production environment configuration

The deployed frontend and backend use the URLs listed in the Live application section. The backend is configured through Render environment variables; the production secrets are not stored in the repository.

Important backend variables:

| Variable | Purpose |
|---|---|
| `PORT` | Port supplied by Render |
| `SPRING_DATASOURCE_URL` | TiDB JDBC URL, using TLS (`sslMode=VERIFY_IDENTITY`) |
| `DB_USERNAME` / `DB_PASSWORD` | TiDB credentials |
| `SPRING_JPA_DATABASE_PLATFORM` | `org.hibernate.dialect.MySQLDialect` for TiDB's MySQL compatibility |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Google OAuth Web client credentials |
| `ADMIN_EMAILS` | Comma-separated Admin Google email allow-list |
| `JWT_SECRET` | Production-only JWT signing secret |
| `FRONTEND_BASE_URL` | `https://academic-erp-fee-payment-web.onrender.com` (CORS origin) |
| `FRONTEND_REDIRECT_URL` | `https://academic-erp-fee-payment-web.onrender.com/oauth/callback` |

The frontend build variable is:

```env
VITE_API_BASE_URL=https://academic-erp-fee-payment-api.onrender.com
```

The Render free backend may spin down after inactivity, so the first request after an idle period can take longer while the service wakes.

## API overview

All protected endpoints require a valid JWT in the `Authorization: Bearer <token>` header.

| Method | Endpoint | Role / purpose |
|---|---|---|
| `GET` | `/api/me` | Authenticated user's profile and role |
| `POST` | `/api/auth/logout` | Logout acknowledgement; frontend removes its stored JWT |
| `GET` | `/api/student/fees` | `STUDENT` — list the student's bills |
| `GET` | `/api/student/fees/history` | `STUDENT` — bill and instalment history |
| `POST` | `/api/student/fees/pay` | `STUDENT` — record an instalment |
| `GET` | `/api/admin/fees` | `ADMIN` — list all fee bills |
| `GET` | `/api/admin/fees/{id}` | `ADMIN` — view one bill |
| `POST` | `/api/admin/fees` | `ADMIN` — create a bill |
| `PUT` | `/api/admin/fees/{id}` | `ADMIN` — update a bill |
| `DELETE` | `/api/admin/fees/{id}` | `ADMIN` — delete a bill when business rules allow |
| `POST` | `/api/admin/fees/mark-overdue` | `ADMIN` — mark overdue bills |

A payment request contains the bill ID and amount, for example:

```json
{
  "feeBillId": 12,
  "amount": 2500.00
}
```

## Validation and exception handling

- Payment amounts must be greater than zero.
- A student can pay only a bill associated with their own roll number.
- An instalment cannot exceed the bill's outstanding balance.
- A fully paid bill cannot accept another payment.
- A bill with recorded payments cannot be deleted through the Admin workflow.
- Unknown Google accounts are rejected; only a registered student email or an allow-listed Admin email can be provisioned.

Expected errors are returned as structured JSON: validation errors use `400`, missing resources use `404`, forbidden operations use `403`, and payment business-rule violations use `422`. Unexpected server errors are returned with a safe generic message rather than a stack trace.

## Individual demo checklist

The project deliverables include a normal flow, exception flow, and Google OAuth demonstration for both roles. A suggested demo sequence is:

### Student normal flow

1. Sign in with a Google account whose email matches a row in `student`.
2. Show the student's assigned bills and their status/balance.
3. Open a partially paid bill and show its payment history.
4. Make another instalment and show the updated balance/status.
5. Make the final instalment and show the bill becoming `PAID`.

### Student exception flow

1. Submit an amount greater than the outstanding balance; show the `422` response and friendly error message.
2. Try to pay a fully paid bill; show that the operation is rejected.
3. Try to access another student's bill; show that ownership is enforced.
4. Sign in with an unregistered Google account; show the `email_not_registered` message.

### Admin flow

1. Sign in using a separate Google account listed in `ADMIN_EMAILS`.
2. Show Admin fee-bill listing and bill-management functions.
3. Show that student-only functionality is not available to an Admin.
4. Attempt to delete a bill with recorded payments; show the business-rule error.

### Explainability / code walkthrough

- New fee-bill attribute: update `FeeBill`, the relevant SQL migration, request/response DTOs and `FeeMapper`.
- Payment business rule: update `FeeBillService.makePayment` and its validation/exception handling.
- Role or route authorization: update `Role`, `SecurityConfig` and `OAuth2LoginSuccessHandler` as appropriate.
- Admin UI: update `frontend/src/pages/AdminDashboard.jsx` and the Admin controller/service.
- Student UI: update `frontend/src/pages/StudentDashboard.jsx` and the Student controller/service.

## Notes and limitations

- Payment processing is simulated; this application does not transfer money or integrate with a payment gateway.
- The allocated scope is Use Case 6.1. Admin bill CRUD is included as supporting functionality aligned with Use Case 6.2; unrelated ERP modules are not implemented.
- Student records must exist in the `student` table before their Google account can be provisioned as a `STUDENT` user.
- The application uses a JWT-based stateless API. Logging out removes the token from the frontend.

---

**Course:** CSE513B — Enterprise Software Development  
**Project:** Academic ERP — Student Fee Payment  
**Use Case:** 6.1
