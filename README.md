# CareFlow Hospital Management System

CareFlow is a Spring Boot backend that exposes hospital data through REST APIs.
It uses Java 21, Spring Boot 3.5.14, Spring Data JPA and JDBC.

## Run the backend

Open the folder containing this README and `pom.xml` with JDK 21 selected. On macOS or Linux run:

```sh
sh mvnw test
sh mvnw spring-boot:run -Dspring-boot.run.arguments="--server.address=127.0.0.1 --server.port=8083"
```

On Windows PowerShell run:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.arguments=--server.address=127.0.0.1 --server.port=8083'
```

Maven needs internet access for the first dependency download. The default demo
profile uses an in-memory H2 database with sample records. The data resets when
the application restarts.

## REST APIs

| Resource | Endpoint |
| --- | --- |
| Departments | `GET /api/departments` |
| Physicians master records | `GET /api/physicians/master` |
| Physicians, paginated | `GET /api/physicians?page=1` |
| Procedure master records | `GET /api/procedures/master` |
| Procedures, searchable and paginated | `GET /api/procedures?page=0&keyword=rhino` |
| Nurses master records | `GET /api/nurses/master` |
| Patients master records | `GET /api/patients/master` |

The department and nurse APIs also provide additional operations; use Postman
or an HTTP client to call the endpoints directly.

## Purva's Procedure backend

Run the demo and use `http://127.0.0.1:8083/api/procedures` as the base URL in Postman.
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
API returns null for that room. The Nurse and Procedure modules share the same
`Undergoes` entity.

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
match the URL. The project's Hibernate schema update adds the existing module's
`Active` and `is_deleted` columns to the three-column Procedures table on startup,
with defaults of true and false respectively.

## Test in Postman

Import `postman/Physician-GET.postman_collection.json`. Open **Get physicians by page** and select Send. Alternatively, choose GET and enter this address directly:

```text
http://127.0.0.1:8083/api/physicians?page=1
```

In Params, change page to 2 and select Send again. No body is needed. On the demo, the first page has five rows (John Dorian through Bob Kelso) and the second has four (Todd Quinlan through Molly Clock). Each row contains name and position. The response includes page, pageSize, totalRecords, totalPages, hasPrevious and hasNext. Omitting page uses page 1. Values below 1 and non-integers return 400. A positive page beyond the last returns 200 with an empty list. POST, PUT and DELETE at the same path return 405.

## Existing remote MySQL database

Stop the local demo. Set the following environment variables in the same PowerShell window. Substitute your actual host and port and use the connection settings required by your database provider.

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:CAREFLOW_DB_URL = "jdbc:mysql://YOUR_HOST:3306/hms"
$env:CAREFLOW_DB_USER = Read-Host "MySQL user"
$env:CAREFLOW_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Password" -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

The backend reads Department, Physician, Procedures, Nurse and Patient. The MySQL profile skips demo initialization. Use a database with the corresponding tables and columns. Switch back with `$env:SPRING_PROFILES_ACTIVE = "demo"` and restart.

## Explain the code

PhysicianController receives the GET request and checks the page number. PhysicianService calculates how many records to skip. PhysicianRepository uses Spring JdbcTemplate to count physicians and read an ordered page using LIMIT and OFFSET. PhysicianPage and PhysicianSummary define the JSON response. For example, page 2 skips the first five records.

The Java packages live under src/main/java/com/Team9. The entry point is HospitalManagementSystemApplication in the parent package so Spring can scan each feature. This build uses Java 21 and Spring Boot 3.5.14, matching the earlier Physician backend.
