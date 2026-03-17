# baz-test-devops

A Spring Boot application with **Flyway** database migrations and **Swagger (OpenAPI 3)** API documentation. It exposes a sample REST API for a "sample" entity with full CRUD operations.

## Features

- **Spring Boot 3.2** with Java 17+
- **Flyway** – versioned database migrations (PostgreSQL)
- **Spring Data JPA** – persistence with PostgreSQL
- **Springdoc OpenAPI** – interactive Swagger UI and OpenAPI 3 docs
- **Environment-based config** – database credentials via `.env` (optional)

## Prerequisites

- **Java 17** or later
- **PostgreSQL**

## Quick start

```bash
# Clone the repository
git clone <your-repo-url>
cd baz-test-devops

# Create a PostgreSQL database (e.g. baztestdevops), then copy env and run
cp .env.example .env
# Edit .env with DB_URL, DB_USERNAME, DB_PASSWORD

source .env && ./gradlew bootRun
```

The application starts on **http://localhost:8080**. Open **http://localhost:8080/swagger-ui.html** to explore the API.

---

## How to start the application

1. Create a PostgreSQL database (e.g. `baztestdevops`).

2. Copy the environment template and set your credentials:

   ```bash
   cp .env.example .env
   ```

   Edit `.env` and set:

   ```bash
   DB_URL=jdbc:postgresql://localhost:5432/baztestdevops
   DB_USERNAME=your_username
   DB_PASSWORD=your_password
   ```

3. Run the application with the environment variables loaded:

   ```bash
   source .env && ./gradlew bootRun
   ```

   On Windows (PowerShell):

   ```powershell
   Get-Content .env | ForEach-Object { if ($_ -match '^([^#][^=]+)=(.*)$') { [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process') } }
   .\gradlew.bat bootRun
   ```

### Running the packaged JAR

```bash
./gradlew build
java -jar build/libs/baz-test-devops-0.0.1-SNAPSHOT.jar
```

Ensure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` are set in the environment (or use defaults from `application.yml`).

---

## Expected output

### 1. Startup logs

When the application starts successfully, you should see logs similar to:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.5)

INFO  ... Started BazTestDevopsApplication in X.XXX seconds
INFO  ... Tomcat started on port 8080 (http) with context path ''
```

You will also see:

- **Flyway** – migration validation and execution (e.g. `Successfully applied 1 migration`)
- **HikariCP** – datasource pool started
- **JPA** – `EntityManagerFactory` initialized

### 2. Swagger UI

- **URL:** http://localhost:8080/swagger-ui.html  
- **Expected:** A web page with the OpenAPI UI listing the **Sample** tag and operations:
  - `GET /api/samples` – get all samples
  - `GET /api/samples/{id}` – get sample by ID
  - `POST /api/samples` – create sample
  - `PUT /api/samples/{id}` – update sample
  - `DELETE /api/samples/{id}` – delete sample

You can try each operation from the UI.

### 3. OpenAPI (JSON) spec

- **URL:** http://localhost:8080/v3/api-docs  
- **Expected:** JSON document describing the API (OpenAPI 3.0).

### 4. Sample API responses

**GET /api/samples** (empty at first):

```json
[]
```

**POST /api/samples** with body:

```json
{
  "name": "My Sample",
  "description": "A sample description"
}
```

**Expected response (201 Created):**

```json
{
  "id": 1,
  "name": "My Sample",
  "description": "A sample description",
  "createdAt": "2026-03-13T10:00:00.000Z",
  "updatedAt": "2026-03-13T10:00:00.000Z"
}
```

**GET /api/samples/1** – returns the same object (200 OK).

**GET /api/samples/999** – returns `404 Not Found` when the ID does not exist.

---

## Configuration

| Setting            | Description                    | Default (application.yml)     |
|--------------------|--------------------------------|-------------------------------|
| `server.port`      | HTTP port                      | `8080`                        |
| `DB_URL`           | JDBC URL (env)                 | `jdbc:postgresql://localhost:5432/baztestdevops` |
| `DB_USERNAME`      | Database user (env)            | `postgres`                    |
| `DB_PASSWORD`      | Database password (env)        | `postgres`                    |

---

## API summary

| Method   | Path             | Description        |
|----------|------------------|--------------------|
| `GET`    | `/api/samples`   | List all samples   |
| `GET`    | `/api/samples/{id}` | Get one sample by ID |
| `POST`   | `/api/samples`   | Create a sample    |
| `PUT`    | `/api/samples/{id}` | Update a sample  |
| `DELETE` | `/api/samples/{id}` | Delete a sample  |

Request body for create/update:

```json
{
  "name": "string (required, max 255)",
  "description": "string (optional, max 500)"
}
```

---

## Project structure

```
src/main/java/com/example/baztestdevops/
├── BazTestDevopsApplication.java   # Main entry point
├── controller/
│   └── SampleController.java       # REST API
├── dto/
│   ├── SampleRequest.java
│   └── SampleResponse.java
├── entity/
│   └── SampleEntity.java           # JPA entity
└── repository/
    └── SampleEntityRepository.java # Spring Data JPA

src/main/resources/
├── application.yml                 # Main config
└── db/migration/
    └── V1__init_schema.sql         # Flyway migration
```

---

## Build

```bash
./gradlew build
```

Tests (if added) run as part of `build`. To skip tests:

```bash
./gradlew build -x test
```

---

## License

This project is provided as-is for reference and local use.
