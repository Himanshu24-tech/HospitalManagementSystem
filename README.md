# HospitalManagementSystem

CareFlow team project with one Physician REST endpoint. The directory returns names and positions, five records per page, in employee ID order. The four remaining team modules and the original template directories are included for ongoing development.

## Run locally

Install a Java 21 JDK. Extract the archive and open HospitalManagementSystem, the folder containing pom.xml, in VS Code. From PowerShell run:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

On Linux or macOS use `./mvnw`. The first run needs Maven Central for Maven and the project dependencies. The default demo uses an in-memory H2 database with the nine Physician entries from the supplied SQL example. It resets on restart.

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

The MySQL profile reads the existing Physician table. Its queries use EmployeeID, Name and Position. Schema generation and SQL initialization are disabled for MySQL. A database account with SELECT access to Physician is sufficient for these queries. Switch back with `$env:SPRING_PROFILES_ACTIVE = "demo"` and restart.

## Explain the code

PhysicianController receives the GET request and checks the page number. PhysicianService calculates how many records to skip. PhysicianRepository uses Spring JdbcTemplate to count physicians and read an ordered page using LIMIT and OFFSET. PhysicianPage and PhysicianSummary define the JSON response. For example, page 2 skips the first five records.

The Java packages live under src/main/java/com/Team9. The entry point is HospitalManagementSystemApplication in the parent package so Spring can scan each feature. This build uses Java 21 and Spring Boot 3.5.14, matching the earlier Physician backend.
