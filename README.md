# HRM Platform | Human resource management

A full-stack application for managing employee records, contracts, payroll and performance reviews. The React interface uses a Spring Boot API backed by MongoDB. Apache Lucene handles search, and Kafka consumers update related records and performance statistics in the background.

## Main workflows

| Area | What users can do |
| --- | --- |
| People and organization | Maintain employee profiles, departments, positions and the organization tree. |
| Contracts and compensation | Manage contracts, payroll, allowances, rewards and disciplinary records. |
| Performance | Assign KPIs, record task results, review employees and inspect performance reports. |
| Administration | Manage user accounts and roles. The frontend uses permission checks to control navigation. |

## How data moves

**Search.** The backend maps domain objects to Lucene documents. At startup, the employee service rebuilds its index from MongoDB. The index service updates documents by ID and stores indexes on disk under `lucene-index/` by default. See [LuceneIndexService](src/main/java/com/hrm/lucene/LuceneIndexService.java).

**Review statistics.** Creating or changing a review publishes a Kafka event. The [review consumer](src/main/java/com/hrm/kafka/consumer/PerformanceReviewConsumer.java) processes the event and updates statistics for the review period. A dashboard can briefly show earlier totals while the consumer catches up.

## Run locally

Use JDK 24 (the compiler target in [pom.xml](pom.xml)), Maven, MongoDB, a Kafka broker and Node.js 22.12+ with npm. Run the API and UI in separate terminals. The examples below use PowerShell.

### 1. Configure the backend

Start MongoDB and Kafka. From the repository root, create the local properties file if it does not exist:

```powershell
if (-not (Test-Path src/main/resources/application.properties)) {
    Copy-Item src/main/resources/application.properties.example src/main/resources/application.properties
}
```

The [properties template](src/main/resources/application.properties.example) reads environment variables. This example uses local services and generates a temporary HS512 signing key for the current PowerShell session.

```powershell
$env:MONGODB_URI = 'mongodb://localhost:27017/hrm'
$env:MONGODB_DATABASE = 'hrm'
$env:APP_JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(64))
$env:KAFKA_BOOTSTRAP_SERVERS = 'localhost:9092'
$env:KAFKA_CONSUMER_GROUP_ID = 'hrm-local'
$env:KAFKA_CONSUMER_AUTO_OFFSET_RESET = 'earliest'
$env:KAFKA_CONSUMER_KEY_DESERIALIZER = 'org.apache.kafka.common.serialization.StringDeserializer'
$env:KAFKA_CONSUMER_VALUE_DESERIALIZER = 'org.springframework.kafka.support.serializer.JsonDeserializer'
$env:KAFKA_TRUSTED_PACKAGES = 'com.hrm.events'
$env:KAFKA_PRODUCER_KEY_SERIALIZER = 'org.apache.kafka.common.serialization.StringSerializer'
$env:KAFKA_PRODUCER_VALUE_SERIALIZER = 'org.springframework.kafka.support.serializer.JsonSerializer'
mvn spring-boot:run
```

Use PowerShell 7.2+ for the key generation command. Replacing the key invalidates previously issued tokens. If your broker disables automatic topic creation, provision these topics first:

- `employee-events`, `department-events`, `position-events`, `contract-events`
- `performance-review-created`, `performance-review-updated`, `performance-calculation`

### 2. Start the frontend

```powershell
Set-Location frontend
npm ci
npm run dev
```

Open [http://localhost:5173](http://localhost:5173). Several components call `http://localhost:8080` directly, so keep the API on port 8080 for this setup. Run `npm run build` from the same directory to check the production bundle.

### 3. Verify a workflow

Sign in with an existing test account in your MongoDB database. The repository does not supply default credentials. With suitable test records and permissions, search for an employee, open their profile and create a review. Check the statistics for the same period after Kafka processes the event.

## Implementation notes

- [Backend](src/main/java/com/hrm) — Spring Boot 3, Spring Data MongoDB, Spring Security, JWT, Lucene and Spring Kafka.
- [Frontend](frontend/src) — React 19, Vite, Ant Design, Tailwind CSS, Axios and ExcelJS.
- [Security configuration](src/main/java/com/hrm/config/SecurityConfig.java) — several API routes allow anonymous access. Use synthetic data locally and review server-side authorization before deploying with employee records.
