# Fraud Detection API

A rule-based transaction screening API built with Java 21, Spring Boot, Maven, and PostgreSQL. It saves valid transactions and their screening decisions, and returns recent transactions newest first.

| Amount | Result |
|---|---|
| Greater than 0 and below 1000 | `ALLOW` / `BELOW_THRESHOLD` |
| 1000 or above | `REVIEW` / `HIGH_AMOUNT` |
| Zero, negative, or missing | `400 Bad Request` |

## Run locally on Windows

1. Install Java 21 and PostgreSQL.
2. In pgAdmin, create a database named `fraud_detection`. Open its Query Tool and run the contents of `schema.sql`.
3. Open PowerShell in the folder containing `pom.xml` and run the commands below. Enter your local PostgreSQL password when prompted. This example assumes PostgreSQL is on `127.0.0.1:5432` and uses the `postgres` account.

```powershell
$dbCredential = Get-Credential -UserName 'postgres' -Message 'Enter your local PostgreSQL password'
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:5432/fraud_detection'
$env:SPRING_DATASOURCE_USERNAME = $dbCredential.UserName
$env:SPRING_DATASOURCE_PASSWORD = $dbCredential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8085"
```

## Try the API

Leave the server running and use a second PowerShell terminal.

```powershell
$url = 'http://localhost:8085/api/transactions'
Invoke-RestMethod -Method Post -Uri $url -ContentType 'application/json' -Body '{"amount":1500.00}'
Invoke-RestMethod -Method Get -Uri $url | ConvertTo-Json -Depth 5
```

The POST returns `REVIEW / HIGH_AMOUNT`. The GET shows the saved transaction with its ID and timestamp. Try `250.00` for an `ALLOW` decision or `0` for a `400 Bad Request` response.