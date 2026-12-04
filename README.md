# Academic ERP — Student Fee Payment (Use Case 6.1)

Individual mini-project for Enterprise Software Development. Implements use case
**6.1 Student Fee Payment** from the Academic ERP use-case document:

> Allow the student to login to the portal and display the student's bills which
> are due. Every student may have a different bill amount or even multiple
> bills. Allow the student to pay the bill in multiple instalments and track
> all of them towards the total payment.

Also includes the Admin (Accounts department) side of fee management (aligned
with use case 6.2) since bills must exist and be manageable for 6.1 to be
demoable end-to-end, and the project deliverables require both an Admin and a
Normal User role.

- Frontend: https://academic-erp-fee-payment-web.onrender.com/
- Backend: https://academic-erp-fee-payment-api.onrender.com/

## Stack

- **Frontend:** React 18 + Vite, axios, react-router
- **Backend:** Spring Boot 3 (Java 17), Spring Security, Spring OAuth2 Client, Spring Data JPA
- **Database:** MySQL 8
- **Auth:** Google OAuth 2.0 login → backend issues a short-lived JWT → frontend
  stores it and sends it as a Bearer token on every API call. RBAC (`ADMIN`,
  `STUDENT`) is enforced server-side via Spring Security method security.

## Project layout

```
fee-payment-project/
├── backend/           Spring Boot application (Maven)
├── frontend/          React application (Vite)
├── database/          create_/alter_/insert_ SQL scripts (Deliverable #2c)
└── docs/              Database design document (Deliverable #2)
```

## 1. Database setup

```bash
mysql -u root -p < database/create_fee_payment.sql
mysql -u root -p < database/alter_fee_payment.sql
mysql -u root -p < database/insert_fee_payment.sql
```

This creates the `academic_erp_fees` database with `student`, `app_user`,
`fee_bill`, and `payment` tables, plus seed data for two students and a mix of
pending / partially-paid / paid bills.

**Before running the insert script**, replace the two placeholder student
emails in `database/insert_fee_payment.sql` with real Gmail addresses you
control — one for your "Normal User / Student" demo account. The separate
Admin Google account does not need a DB row; it is provisioned automatically
on first login (see below).

## 2. Google OAuth setup

The project requires two separate Google accounts, per the deliverable spec:
one for Admin (Accounts dept employee), one for Normal User (Student).

1. Go to [Google Cloud Console → Credentials](https://console.cloud.google.com/apis/credentials).
2. Create an **OAuth 2.0 Client ID** (Web application).
3. Add authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
4. Add authorized JavaScript origin: `http://localhost:5173`
5. Copy the Client ID and Client Secret.

Set these as environment variables before starting the backend (or edit
`backend/src/main/resources/application.yml` directly — look for the
`REPLACE_WITH_YOUR_GOOGLE_CLIENT_ID` placeholders):

```bash
export GOOGLE_CLIENT_ID=your-client-id.apps.googleusercontent.com
export GOOGLE_CLIENT_SECRET=your-client-secret
export ADMIN_EMAILS=your.accounts.admin@gmail.com
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
export JWT_SECRET=$(openssl rand -base64 48)
```

`ADMIN_EMAILS` is a comma-separated allow-list: any Google account in this
list is auto-provisioned as `ADMIN` the first time it logs in. Any Google
account whose email matches a row in the `student` table is auto-provisioned
as `STUDENT` and linked to that roll number. An unrecognized Google account is
rejected with a clear error — no account can self-escalate to Admin.

## 3. Run the backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`.

## 4. Run the frontend

```bash
cd frontend
cp .env.example .env    # adjust VITE_API_BASE_URL if needed
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`.

## 5. Demo script (matches Deliverable #3: Individual Demo)

## Live Deployment

**a) Normal flow (Student):**
1. Sign in with the Student Google account.
2. View bills due (seed data includes a pending Tuition bill and a
   partially-paid Hostel bill).
3. Pay the Hostel bill's remaining balance in a second instalment; status
   moves from `PARTIALLY_PAID` to `PAID`. Pay the Tuition bill partially,
   observe status becomes `PARTIALLY_PAID` and balance due updates.

**b) Exception flow (Student):**
1. Attempt to pay more than the balance due → `422 Unprocessable Entity`
   with a clear message, no 500 error.
2. Attempt to pay a bill already marked `PAID` → rejected with a clear
   message.
3. Log in as Admin and attempt to delete a bill that already has payments
   recorded → rejected with a clear message (no 500 error).
4. Sign in with a Google account not registered as Student or Admin → login
   is rejected with `email_not_registered`, shown as a friendly message on
   the login screen (no crash, no stack trace).

**c) Google OAuth login with Admin and Normal User roles:**
1. Show Student login → redirected to `/student`.
2. Log out, sign in with the Admin Google account → redirected to `/admin`,
   where fee bill CRUD is available and the Student dashboard route is
   blocked (`403`) if navigated to directly.

**d) Where to change the software for new/modified features:**
- New fee bill field → `FeeBill` entity + `create_fee_payment.sql` (or a new
  `alter_*.sql`) + `FeeBillRequest`/`FeeBillResponse` DTOs + `FeeMapper`.
- New business rule on payments → `FeeBillService.makePayment`.
- New role → `Role` enum, `SecurityConfig` authorization rules,
  `OAuth2LoginSuccessHandler` provisioning logic.
- New admin screen → `AdminDashboard.jsx` + a new `/api/admin/**` controller.
- New student screen → `StudentDashboard.jsx` + a new `/api/student/**` controller.

## Error handling

All expected error conditions (validation failures, not-found, overpayment,
unauthorized access, disabled accounts, duplicate/invalid OAuth accounts)
return structured JSON with an appropriate HTTP status (400/403/404/422) via
`GlobalExceptionHandler` — the application never surfaces a raw 500 page for
an expected error condition.
