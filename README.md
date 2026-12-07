# CareFlow Hospital Management System

CareFlow is a Spring Boot backend that exposes hospital data through REST APIs.
It uses Java 21, Spring Boot 3.5.14, Spring Data JPA and JDBC.

## Run the backend

Open the folder containing this README and `pom.xml` with JDK 21 selected. On macOS or Linux run:

```sh
sh mvnw test
sh mvnw spring-boot:run -Dspring-boot.run.arguments="--server.address=127.0.0.1 --server.port=8082"
```

On Windows PowerShell run:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.arguments=--server.address=127.0.0.1 --server.port=8082'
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
| Procedures, searchable and paginated | `GET /api/procedures?page=0&keyword=ECG` |
| Nurses master records | `GET /api/nurses/master` |
| Patients master records | `GET /api/patients/master` |

The department and nurse APIs also provide additional operations; use Postman
or an HTTP client to call the endpoints directly.

## Test in Postman

Import `postman/Physician-GET.postman_collection.json`. Open **Get physicians by page** and select Send. Alternatively, choose GET and enter this address directly:

```text
http://localhost:8080/api/physicians?page=1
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
