# CareFlow Physician Backend

A standalone Spring Boot REST backend for the Physician master table. The frontend can run on another laptop and call this API. The backend can use the existing Aiven MySQL database. A local H2 demo profile is included for testing without Aiven credentials.

## Physician master table and links

`Physician` is the master table. It is linked through the supplied schema to:

- `Department` through `Affiliated_With`, and as a department head through `Department.Head`
- `Procedures` through `Trained_In`
- `Appointment`
- `Patient` through `Patient.PCP`
- `Patient`, `Medication`, and `Appointment` through `Prescribes`
- `Patient`, `Procedures`, `Stay`, and `Nurse` through `Undergoes`

The physician detail API returns related names, department roles, appointment dates, certification dates, prescription summaries, and procedure summaries. It does not return Physician SSNs, Patient SSNs, patient addresses, or phone numbers.

## API endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | `/api/physicians?page=1&search=` | Paginated list and optional case-insensitive search across name and position. Each page has five records. |
| GET | `/api/physicians/{employeeId}` | Physician details and related table summaries. |
| POST | `/api/physicians` | Add a Physician row. |
| PUT | `/api/physicians/{employeeId}` | Update name, position, and SSN for a row. |

The API returns `employeeId` so the frontend can call the correct detail and update URL. The UI can keep it hidden from the table.

### POST body

```json
{
  "employeeId": 10,
  "name": "Himanshu Pardhi",
  "position": "Physician",
  "ssn": 101010101
}
```

The supplied SQL does not auto-generate `EmployeeID`, and both `EmployeeID` and `SSN` are required. Use an unused EmployeeID when creating a row. SSN in this example is dummy test data.

### PUT body

```json
{
  "name": "Himanshu P.",
  "position": "Senior Physician",
  "ssn": 101010101
}
```

Duplicate EmployeeID returns HTTP 409. Invalid request fields return HTTP 400. Unknown physician IDs return HTTP 404.

## Run locally with demo data

Install Java 21 and open the folder containing `pom.xml` in VS Code.

Windows PowerShell:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

macOS or Linux:

```bash
./mvnw test
./mvnw spring-boot:run
```

The demo uses H2 and loads sample records from the supplied SQL data. The demo database is in memory and resets when the application restarts.

Import `postman/CareFlow-Physician-Backend.postman_collection.json` into Postman. The collection includes page 1, page 2, search, details, POST, and PUT examples.

## Run against the Aiven MySQL database

Set these variables on the backend laptop. Use the connection URL, host, port, database name, username, and password provided by Aiven. Keep the password on the backend laptop as an environment variable and do not commit it to Git.

Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:CAREFLOW_DB_URL = "jdbc:mysql://YOUR_AIVEN_HOST:YOUR_PORT/YOUR_DATABASE?sslMode=REQUIRED"
$env:CAREFLOW_DB_USER = "YOUR_AIVEN_USER"
$env:CAREFLOW_DB_PASSWORD = "YOUR_AIVEN_PASSWORD"
$env:CAREFLOW_CORS_ALLOWED_ORIGIN = "http://FRONTEND_LAPTOP_IP:FRONTEND_PORT"
.\mvnw.cmd spring-boot:run
```

The MySQL profile does not create or change tables. The Aiven database must already contain the supplied schema. The database user needs SELECT, INSERT, and UPDATE permissions for the Physician table and SELECT permissions for the linked tables. In Aiven, allow the backend laptop's public IP address to connect to the database service.

The backend listens on port 8080 on the network interfaces. The frontend machine should call `http://BACKEND_LAPTOP_IP:8080/api/physicians`. Allow inbound port 8080 through the backend laptop firewall for the frontend laptop. CORS uses `CAREFLOW_CORS_ALLOWED_ORIGIN`, which must match the frontend's exact scheme, IP or hostname, and port.

## Main code flow

`PhysicianController` receives API requests. `PhysicianService` applies the five-record paging rule, search, and create/update operations. `PhysicianRepository` runs SQL queries with JdbcTemplate. A detail request first finds the Physician row, then loads its related table summaries.

## Purva's Procedure backend

Run the demo and use `http://127.0.0.1:8080/api/procedures` as the base URL in Postman.
The demo loads seven procedures, 15 training records and six procedure history records from the hospital script.

| Task | Method and path |
| --- | --- |
| List five records at a time | `GET /api/procedures?page=0` |
| Read the next two demo records | `GET /api/procedures?page=1` |
| Search by part of a name | `GET /api/procedures?keyword=rhino&page=0` |
| Show one procedure | `GET /api/procedures/1` |
| Show its physician training history | `GET /api/procedures/1/physicians` |
| Show patient and care team history | `GET /api/procedures/1/undergoes` |
| Add a procedure | `POST /api/procedures` |
| Edit its name and cost | `PUT /api/procedures/8` |

Use `content` for the rows and `totalPages` for pagination. Keep each row's `code` for
the edit and detail URLs. The detail query matches `Procedures.Code` to
`Trained_In.Treatment`, then looks up each physician's name using `Physician.EmployeeID`.
These dates describe past certifications. A procedure with no training records returns
`[]`. An unknown code returns HTTP 404.

The `Undergoes` query uses the procedure code to return the patient's name, procedure date,
physician, assisting nurse and room. An unassigned nurse appears as null. The sample
record for procedure 7 references a stay belonging to a different patient, so the
API returns null for that room. The Nurse and Procedure modules each map `Undergoes` through their own entity and repository.

In Postman select **Body**, **raw**, **JSON**. Send this body with POST.

```json
{"code": 8, "name": "ECG", "cost": 450}
```

Send this body with PUT to update the same record.

```json
{"code": 8, "name": "Resting ECG", "cost": 500}
```

Use a unique positive integer code, a nonblank name of at most 30 characters and a
nonnegative cost. A duplicate code returns HTTP 409. The code in the PUT body must
match the URL. The demo SQL initializes `Active` and `is_deleted` with defaults of true and false.
Existing MySQL databases need these status columns before the JPA modules run.
Schema changes are applied explicitly to the database.
Import `postman/Procedure-API.postman_collection.json` to run all 17 Procedure checks.
