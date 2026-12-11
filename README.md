# Employees API

A Java 21 and Spring Boot REST API for employee management. Employee data is stored in an embedded H2 database.

## Run

If `EMPLOYEES_API_TOKEN` is not set, the application generates a temporary token at startup and prints it in the Spring Boot console. That token is valid only for the current run.

To keep a token stable across restarts, set it in PowerShell before starting the application:

```powershell
$env:EMPLOYEES_API_TOKEN = [guid]::NewGuid().ToString("N")
.\mvnw.cmd spring-boot:run
```

Keep the configured token available for API requests.

The database is in memory and is recreated when the application stops. Run tests with:

```shell
.\mvnw.cmd test
```

## Jenkins pipeline and local run

The `Jenkinsfile` runs `mvnw clean verify` and archives the executable JAR. In Jenkins, create a **Pipeline** job, choose **Pipeline script from SCM**, configure the GitHub repository and branch, and set **Script Path** to `Jenkinsfile`. The Jenkins agent must have Java 21 available.

After a successful build, download the JAR from the build's **Artifacts** section. For a local run, copy it to a folder such as `C:\apps\empleados`, open PowerShell there, and run:

```powershell
java -jar .\empleados-0.0.1-SNAPSHOT.jar
```

The API is then available at `http://localhost:8080`. If `EMPLOYEES_API_TOKEN` is not set, copy the temporary token printed in the Spring Boot console and use it as the Bearer token in Postman. H2 is in-memory, so its data is lost when the process stops.

## API

All endpoints are rooted at `/employees`. Create accepts a single employee object or an array of employee objects. If `active` is omitted on creation, it defaults to `true`. `dateOfBirth` uses `dd-MM-yyyy`.

All `/employees` endpoints require the header `Authorization: Bearer <your-token>`. The token is read from `EMPLOYEES_API_TOKEN` or generated temporarily when that variable is absent; it is not stored in source control. Swagger UI provides an **Authorize** control for the same Bearer token. H2 Console, OpenAPI documentation, and the health endpoint remain accessible without this API token for local development. For production, configure a securely managed `EMPLOYEES_API_TOKEN` rather than logging a generated token.

| Method | Path | Description |
|---|---|---|
| GET | `/employees` | List employees |
| GET | `/employees/{id}` | Get an employee |
| POST | `/employees` | Create one or more employees |
| PUT | `/employees/{id}` | Update the provided employee fields |
| DELETE | `/employees/{id}` | Delete an employee |
| GET | `/employees/search?name={name}` | Case-insensitive partial match across name fields |

Interactive API documentation is available at `/swagger-ui.html`; the OpenAPI document is at `/v3/api-docs`. The health check is exposed at `/actuator/health`.

### Example request

```json
{
  "firstName": "Ana",
  "secondName": "Maria",
  "paternalLastName": "Lopez",
  "maternalLastName": "Garcia",
  "age": 35,
  "sex": "FEMALE",
  "dateOfBirth": "15-05-1990",
  "position": "Analyst"
}
```

The API returns validation errors as JSON with a `fieldErrors` array. Employee data contains personal information; configure authentication, authorization, TLS, and a production database before exposing the service outside a trusted local environment.
