# MegaSupply POS: Backend

Spring Boot REST API for a mobile-phone and accessory shop: billing, inventory, customers with loyalty points,
repairs, returns, offline-order recovery and reports.

| | |
|---|---|
| Language / framework | Java 17, Spring Boot 4 (Spring Security, Spring Data JPA, Validation) |
| Database | MySQL (schema is created and updated automatically by Hibernate `ddl-auto=update`) |
| Port | `8080` (API base path `/api/v1`) |
| Authentication | JWT: 15-minute access token + 7-day refresh token (revoked at logout) |

## 1. Requirements

- JDK 17 or newer
- MySQL 8 running on `localhost:3306`
- Nothing else to install: the Maven wrapper (`mvnw`) is included

## 2. First-time setup

1. Create a file named `.env` **next to `pom.xml`** (it is ignored by Git, never commit it):

   ```
   DB_PASSWORD=your-mysql-password
   JWT_SECRET=<a Base64 string of at least 32 bytes>
   # Only for the very first start on an EMPTY database (creates the first administrator):
   BOOTSTRAP_ADMIN_USERNAME=admin
   BOOTSTRAP_ADMIN_PASSWORD=choose-a-strong-password
   ```

   Generate a JWT secret in PowerShell:

   ```powershell
   $b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
   ```

   Optional keys: `DB_URL`, `DB_USERNAME` (default `root`), `MAIL_USERNAME`, `MAIL_PASSWORD`, `SHOW_SQL=true`.

2. Start the server:

   ```
   mvnw.cmd spring-boot:run        (Windows)
   ./mvnw spring-boot:run          (macOS / Linux)
   ```

3. Log in with the bootstrap administrator, change the password, then **remove `BOOTSTRAP_ADMIN_PASSWORD` from `.env`**.
   The bootstrap does nothing once any user exists.

## 3. Roles

| Action | Cashier | Admin |
|---|---|---|
| Billing, customers (list, add, edit), receive stock (add units only), view repairs | yes | yes |
| Add/edit/delete phones, accessories, categories, CSV import | no | yes |
| See buying prices and profit | no (hidden by the server) | yes |
| Discount above `pos.discount.cashier-max-percent` (default 10%) | refused | yes |
| Process returns, return history, sales PDF, register users | no | yes |
| Delete customers | no | yes |
| Dismiss refused offline orders | no | yes |

## 4. API overview (base path `/api/v1`)

| Area | Endpoints |
|---|---|
| Auth | `POST /auth/login`, `POST /auth/refresh-token`, `POST /auth/logout` (public); `POST /auth/register` (admin) |
| Customers | `GET /customer/get-all`, `POST /customer/save`, `PUT /customer/update/{id}`, `DELETE /customer/delete/{id}` (admin) |
| Inventory | `/mobile-phone/...`, `/accessory/...` (including `POST /accessory/import`), `/categories/...` |
| Stock | `POST /stock/mobile-phone/{id}/receive`, `POST /stock/accessory/{id}/receive` |
| Orders | `POST /order/place-order`, `GET /order/get-all`, `GET /order/search?from=&to=`, `GET /order/export/pdf` (admin) |
| Dashboard | `GET /dashboard/summary` (today, last 30 days, all-time profit; profit for admins only) |
| Returns (admin) | `POST /returns/process`, `GET /returns/history` |
| Repairs | `/repair-job/...`; public tracking: `GET /public/track-repair/{trackingCode}` |
| Refused offline orders | `POST /rejected-orders`, `GET /rejected-orders`, `POST /rejected-orders/{id}/resolve`, `POST /rejected-orders/{id}/dismiss` (admin) |

All responses use the shape `{ "code": 200, "message": "...", "data": ... }`.

## 5. Security features

- Passwords stored as BCrypt hashes; secrets come from `.env`, never from source code.
- The server recalculates prices, totals and profit itself. It never trusts the browser.
- Access and refresh tokens are separate types; refresh tokens are revoked at logout.
- 5 wrong passwords lock a username from that computer for 15 minutes.
- Refunds are calculated by the server and limited to what was bought and not yet returned.
- Loyalty points are checked and deducted by the server; the same order sent twice is saved once (`clientOrderId`).
- Input is validated (`@Valid`); error responses never contain internal details.
- Audit lines (logins, orders, returns, stock) are written to the log.

## 6. Tests

```
mvnw.cmd test
```

Tests use an in-memory H2 database (`src/test/resources/application.properties`), so MySQL and `.env` are not needed.

## 7. Production

```
mvnw.cmd clean package -DskipTests
java -jar target\pos-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

Run it from the folder that contains `.env`. The `prod` profile (see `application-prod.properties`) turns off SQL logging
and Swagger, hides error details and writes `logs/pos.log` (rotated, 30 files).

- **Backups:** schedule `scripts/backup-db.bat` daily (Windows Task Scheduler), set the `MYSQL_PWD` environment variable,
  copy the backups to another disk, and test a restore into a scratch database now and then.
- **Before every upgrade:** take a backup first, because the schema is changed automatically.
- **HTTPS:** put a reverse proxy (for example Caddy) in front and set `app.cors.allowed-origins` to the site address.
  The browser's offline mode needs HTTPS (or `localhost`).

## 8. Troubleshooting

| Message | Meaning |
|---|---|
| `Could not resolve placeholder 'JWT_SECRET'` / `'DB_PASSWORD'` | `.env` is missing or is not in the folder you run from |
| `JWT_SECRET must decode to at least 32 bytes` | The secret is too short; generate a new one |
| `Access denied for user 'root'` | The password in `.env` does not match MySQL |
| `There are no users yet, so nobody can log in` (in the log) | Set the two `BOOTSTRAP_ADMIN_*` values and restart |
| HTTP 429 at login | Too many wrong passwords; wait 15 minutes (or restart the server) |

## 9. Known limitations

- Login lock-out counters live in memory and reset when the server restarts.
- Access tokens stay valid until they expire (15 minutes) even after logout.
- The schema is managed by Hibernate; a migration tool such as Flyway would be safer for a larger deployment.
- Date ranges are read in the server's time zone.
