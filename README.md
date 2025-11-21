# ATM Simulator (JavaFX + SQL Server)

This project emulates an ATM client with account lifecycle management, secure cash operations, and RBAC-driven dashboards. It targets a layered MVC architecture that cleanly separates UI logic, request orchestration, business rules, and persistence.

## Feature Scope
- Account lifecycle: registration, login, profile updates, RBAC (customer, teller, admin)
- Secure cash operations: deposit, withdrawal, balance inquiry w/ PIN or password challenge + warning dialogs
- Balance & history: real-time balance card plus transaction timeline with filters
- OTP delivery: Jakarta Mail + Gmail SMTP for sensitive flows (registration, password reset, high-value transfers)
- Dashboard: role-aware cards, quick actions, transaction insights, alerts

## Tech Stack
- Java 21+/25 target, Maven
- JavaFX Controls + FXML for UI
- SQL Server 2019+ via JDBC driver
- Jakarta Mail + Gmail SMTP (app passwords)
- BCrypt for password/PIN hashing
- SLF4J API + Logback backend for structured logging

## Module Layout (MVC + Services)
```
src/main/java/org/example/atm
├── App.java                # JavaFX bootstrapper
├── config/
│   ├── DatabaseConfig.java # Central JDBC pool builder
│   └── MailConfig.java     # Gmail SMTP + OTP settings
├── controller/
│   ├── AuthController.java
│   ├── DashboardController.java
│   ├── DepositController.java
│   ├── WithdrawalController.java
│   └── BalanceController.java
├── dto/
│   ├── AccountRegistrationRequest.java
│   ├── Credentials.java
│   └── TransactionFilter.java
├── model/
│   ├── Account.java
│   ├── Role.java
│   ├── Transaction.java
│   └── enums (TransactionType, TransactionStatus)
├── repository/
│   ├── AccountRepository.java
│   ├── RoleRepository.java
│   └── TransactionRepository.java
├── service/
│   ├── AccountService.java
│   ├── AuthService.java
│   ├── OtpService.java
│   └── TransactionService.java
├── util/
│   ├── BCryptUtils.java
│   ├── FxViewLoader.java
│   └── MailTemplateBuilder.java
└── view/
    └── ViewControllerBridge.java # helper to wire controllers + FX
```
FXML layouts reside in `src/main/resources/view/` mirroring controller names (e.g., `login.fxml`, `dashboard.fxml`). Styling lives under `resources/css/` (e.g., `theme.css`). Shared icons/images go in `resources/assets/`.

## Database Sketch
- `accounts` (id, username, email, hashed_password, hashed_pin, status, created_at, updated_at)
- `roles` (id, code, name)
- `account_roles` (account_id, role_id)
- `transactions` (id, account_id, type, amount, balance_snapshot, status, message, created_at)
- `otp_tokens` (id, account_id, code, purpose, expires_at, consumed)

All money columns use DECIMAL(18,2). Timestamps stored as UTC `datetime2`. Soft-deletes can be managed via a `status` column.

## Flow Highlights
1. **Authentication** – `AuthController` sends UI input → `AuthService` → `AccountService` for persistence + BCrypt verification. Successful login hydrates `SessionContext` (simple singleton) and loads dashboard scene.
2. **Deposit/Withdraw** – Controllers request PIN, call `TransactionService`. Service applies validation, logs warnings, wraps JDBC in transactions, and persists to `transactions` table. Balance updates executed in repository via `UPDATE ... OUTPUT inserted.balance` to prevent race conditions.
3. **Balance & History** – `BalanceController` enforces password re-entry, composes data from account + transaction repositories, and populates FX table/line charts.
4. **OTP** – `OtpService` generates secure code, writes to `otp_tokens`, then sends email through `MailConfig`. Redeem flow verifies expiry + single-use.

## Next Steps
1. Wire Maven dependencies (JavaFX, SQL Server, Jakarta Mail, BCrypt, SLF4J + Logback) and configure the JavaFX Maven plugin.
2. Implement configuration classes that load secrets (DB URL, Gmail credentials) via environment variables or `application.properties`.
3. Build repositories with parameterized SQL, map records to models via lightweight row mappers.
4. Layer services with validation, logging, and auditing hooks.
5. Design FXML screens (login, registration, dashboard, deposit, withdraw, balance/history) and hook them up in controllers.
6. Add integration tests that hit a Dockerized SQL Server or embedded test DB.
