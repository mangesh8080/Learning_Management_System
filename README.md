# LMS Finance Service

A Spring Boot backend service for managing course fee structures, student invoices, idempotent payments, refunds, and student balance summaries.

## Tech Stack
- **Java 17** & **Spring Boot 3.3.5**
- **Spring Data JPA** (MySQL / H2)
- **Jakarta Bean Validation**
- **Springdoc OpenAPI (Swagger UI)**
- **JUnit 5 & Mockito**

## Entity Relationship

```text
+------------------+
|  fee_structures  |
+------------------+
| id (PK)          |
| course_id (UQ)   |
| total_amount     |
| currency         |
| installments     |
+------------------+

+------------------+       1:N       +------------------+       1:N       +------------------+
|     invoices     | --------------- |     payments     | --------------- |     refunds      |
+------------------+                 +------------------+                 +------------------+
| id (PK)          |                 | id (PK)          |                 | id (PK)          |
| student_id       |                 | invoice_id (FK)  |                 | payment_id (FK)  |
| course_id        |                 | amount           |                 | amount           |
| base_amount      |                 | payment_method   |                 | reason           |
| discount_percent |                 | idempotency_key  |                 | created_at       |
| final_amount     |                 | version          |                 +------------------+
| status           |                 | created_at       |
| version          |                 +------------------+
+------------------+
```

## Key Design & Business Rules
- **Precision Money Handling**: All monetary values use `BigDecimal` with `scale = 2` and `RoundingMode.HALF_UP`.
- **Invoice Status Flow**: Automatically derived from `netPaid = totalPaid - totalRefunded` (`CREATED` -> `PARTIALLY_PAID` -> `PAID`). Refunds automatically revert status when applicable.
- **Overpayment & Over-Refund Protection**: Rejects payments exceeding the outstanding invoice balance and refunds exceeding the remaining refundable payment amount (`400 Bad Request`).
- **Active Invoice Guard**: Prevents duplicate active (`CREATED` / `PARTIALLY_PAID`) invoices for the same student and course (`409 Conflict`).
- **Idempotent Payments**: `POST /api/payments` requires an `Idempotency-Key` header. Retrying with the same key returns the existing payment without creating duplicates.
- **Transactional Integrity**: Payment/refund creation and invoice status updates run inside `@Transactional` boundaries with `@Version` optimistic locking.

## Setup & Running Locally

### Option 1: MySQL (Default)
1. Ensure MySQL is running on `localhost:3306`.
2. Provide your database credentials via environment variables (never commit real passwords to Git):
   - `DB_URL` *(optional — defaults to `jdbc:mysql://localhost:3306/lms_finance?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true`)*
   - `DB_USERNAME` *(optional — defaults to `root`)*
   - `DB_PASSWORD` *(your local MySQL password — defaults to empty)*
3. Run:
   - **Git Bash / macOS / Linux:**
     ```bash
     DB_PASSWORD=your_mysql_password mvn spring-boot:run
     ```
   - **PowerShell:**
     ```powershell
     \$env:DB_PASSWORD="your_mysql_password"; mvn spring-boot:run
     ```
   - **Eclipse / STS:** Add `DB_PASSWORD` under **Run As → Run Configurations → Spring Boot App → Environment**, then click **Run**.

### Option 2: H2 In-Memory Database
1. Comment out the MySQL block and uncomment the H2 block in `src/main/resources/application.properties`.
2. Run:
   ```bash
   mvn spring-boot:run
   ```

## Swagger UI
Once running, open:
- `http://localhost:8080/swagger-ui.html`

## Running Unit Tests
```bash
mvn test
```

## API Endpoints
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/fee-structures` | Create fee structure for a course |
| `GET` | `/api/fee-structures/{courseId}` | Get fee structure for a course |
| `POST` | `/api/invoices` | Generate invoice (with optional discount %) |
| `GET` | `/api/invoices/{id}` | Get invoice details & payment summary |
| `GET` | `/api/students/{studentId}/invoices` | List all invoices for a student |
| `POST` | `/api/payments` | Record payment (requires `Idempotency-Key` header) |
| `GET` | `/api/invoices/{id}/payments` | List all payments for an invoice |
| `POST` | `/api/payments/{id}/refund` | Process full or partial refund |
| `GET` | `/api/students/{studentId}/balance` | Get student financial summary |

## Postman Collection
Import `postman/LMS Finance Service - Full Flow.postman_collection.json` into Postman to run the full end-to-end flow:
`Create Fee Structure -> Generate Invoice -> Partial Payment -> Final Payment -> Idempotent Retry -> Partial Refund -> Balance Summary`.
