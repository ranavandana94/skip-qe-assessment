# Skip QE Assessment — Courier Booking System

## Overview

A Java-based UI and API automation framework developed to validate critical business workflows of the Courier Booking
System.

The framework focuses on booking creation, cancellation, shift capacity management and consistency between the UI and
backend.

Key design priorities:

- Maintainability and reusability
- Independent and repeatable tests
- Reliable UI synchronization
- Meaningful business-level assertions
- Clear reporting and failure diagnostics
- Simple, extensible framework architecture

## Tech Stack

| Technology         | Version | Purpose                                |
|--------------------|---------|----------------------------------------|
| Java               | 17      | Programming language                   |
| Maven Wrapper      | 3.9.9   | Build and dependency management        |
| Selenium WebDriver | 4.39.0  | UI automation                          |
| REST Assured       | 6.0.1   | API automation                         |
| TestNG             | 7.11.0  | Test execution and assertions          |
| Jackson            | 2.21.0  | JSON serialization and deserialization |
| Allure             | 2.29.1  | Test reporting integration             |
| SLF4J              | 2.0.17  | Logging abstraction                    |
| Logback            | 1.5.32  | Logging implementation                 |
| Docker Compose     | —       | Application environment                |

## Test Coverage

The framework contains seven automated tests covering critical
business workflows, application metadata and framework configuration.

| Layer     | Scenario              | Key Validations                                                                     |
|-----------|-----------------------|-------------------------------------------------------------------------------------|
| API       | Create booking        | HTTP status, response time, response fields, persistence and shift capacity         |
| API       | Cancel booking        | Booking status, cancellation timestamp and restored capacity                        |
| API       | Application metadata  | Supported vehicle types and zones                                                   |
| UI        | Create booking        | Booking dialog, confirmation notification, booking details and capacity             |
| UI        | Cancel booking        | Confirmation dialog, cancellation status, restored capacity and backend consistency |
| Framework | Configuration loading | Required configuration values                                                       |
| Framework | Runtime overrides     | System property precedence                                                          |

### Business Rules Validated

- An active courier can book an available shift.
- Creating a booking increases the booked count.
- A shift becomes FULL when its capacity is reached.
- A confirmed booking can be cancelled before the shift starts.
- Cancellation restores available capacity.
- Cancelled bookings cannot be cancelled again through the UI.
- Booking information remains consistent across UI and API layers.

## Prerequisites

- Java Development Kit (JDK) 17
- Git
- Google Chrome
- Docker with Docker Compose
- Internet access for initial dependency and browser driver downloads

Maven is provided through the Maven Wrapper.
A separate Maven installation is not required.

Selenium Manager handles compatible ChromeDriver resolution.

## Getting Started

### 1. Start the application under test

Clone the provided Courier Booking System repository:

```bash
git clone https://github.com/uekita/fullstack-booking-system.git
cd fullstack-booking-system
docker compose up -d --build
```

Verify application health:

```bash
docker compose ps
curl -fsS http://localhost:8080/actuator/health
```

Expected health response:

```json
{
  "status": "UP"
}
```

Application endpoints:

| Service         | URL                                   |
|-----------------|---------------------------------------|
| Frontend        | http://localhost:3000                 |
| Backend API     | http://localhost:8080/api             |
| Swagger UI      | http://localhost:8080/swagger-ui.html |
| Health endpoint | http://localhost:8080/actuator/health |

### 2. Clone the automation repository

```bash
git clone https://github.com/ranavandana94/skip-qe-assessment.git
cd skip-qe-assessment
```

On macOS or Linux, if required:

```bash
chmod +x mvnw
```

Verify the environment:

```bash
java -version
./mvnw -version
```

## Test Execution

Run commands from the automation repository root while the
application is running.

### Execute the complete suite

```bash
./mvnw clean test
```

On Windows:

```bash
mvnw.cmd clean test
```

### Selective execution

| Command                                 | Coverage                  |
|-----------------------------------------|---------------------------|
| `./mvnw clean test -Dgroups=api`        | API tests                 |
| `./mvnw clean test -Dgroups=ui`         | UI tests                  |
| `./mvnw clean test -Dgroups=smoke`      | Smoke tests               |
| `./mvnw clean test -Dgroups=regression` | Business regression tests |
| `./mvnw clean test -Dgroups=framework`  | Configuration tests       |

Execute an individual test class:

```bash
./mvnw clean test -Dtest=BookingApiTest
```

Execute UI tests with a visible browser:

```bash
./mvnw clean test -Dgroups=ui -Dheadless=false
```

## Configuration

Environment-specific settings are maintained in:

`src/test/resources/config/local.properties`

| Property                  | Default                   |
|---------------------------|---------------------------|
| ui.base.url               | http://localhost:3000     |
| api.base.url              | http://localhost:8080/api |
| browser                   | chrome                    |
| headless                  | true                      |
| browser.width             | 1440                      |
| browser.height            | 900                       |
| explicit.wait.seconds     | 15                        |
| page.load.timeout.seconds | 30                        |
| api.connection.timeout.ms | 10000                     |
| api.read.timeout.ms       | 15000                     |
| api.response.threshold.ms | 5000                      |

Properties can be overridden at runtime without modifying
configuration files.

Example:

```bash
./mvnw clean test -Dgroups=api -Dapi.response.threshold.ms=3000
```

The response-time threshold is a functional sanity check,
not a performance SLA or load-testing benchmark.

## Framework Architecture

```text
skip-qe-assessment/
├── docs/
│   └── BUG_REPORTS.md
├── src/
│   ├── main/java/com/skip/automation/
│   │   ├── api/
│   │   │   ├── clients/
│   │   │   ├── filters/
│   │   │   ├── models/
│   │   │   └── specifications/
│   │   ├── config/
│   │   ├── driver/
│   │   └── ui/
│   │       ├── components/
│   │       └── pages/
│   └── test/
│       ├── java/com/skip/automation/
│       │   ├── base/
│       │   ├── config/
│       │   ├── testdata/
│       │   └── tests/
│       │       ├── api/
│       │       └── ui/
│       └── resources/
│           ├── config/
│           ├── testdata/
│           └── logback-test.xml
├── .gitignore
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### Design Decisions

| Component               | Responsibility                                       |
|-------------------------|------------------------------------------------------|
| ConfigManager           | Centralized configuration and runtime overrides      |
| DriverFactory           | Browser initialization and timeout configuration     |
| Page Objects            | Encapsulation of UI locators and interactions        |
| UI Components           | Reusable booking modal and notification handling     |
| API Clients             | Encapsulation of REST endpoints                      |
| Specification Factories | Reusable request and response expectations           |
| Request/Response Models | Type-safe JSON serialization and deserialization     |
| TestDataFactory         | Dynamic test data generation from JSON templates     |
| Base Test Classes       | Shared setup, browser lifecycle and fixture creation |
| ApiLoggingFilter        | Centralized API logging and Allure attachments       |

Tests contain business assertions, while framework components
encapsulate technical implementation details.

UI synchronization uses explicit waits rather than hardcoded sleeps.
Entity-specific locators use application-generated IDs instead of
depending on table row positions.

## Test Data Management

Test data templates are maintained under:

`src/test/resources/testdata/`

- Courier emails are generated using UUIDs to avoid conflicts.
- Shift timestamps are generated dynamically in the future.
- Each business test creates its own courier and shift.
- UI tests use API-based fixture setup to reduce execution time.
- Cleanup cancels outstanding bookings where implemented.

Tests do not depend on execution order or existing seeded records.

Historical bookings and associated entities are retained because
the application restricts deletion of entities with booking history.

## Reporting and Logging

### Allure Reporting

Execute the tests:

```bash
./mvnw clean test
```

Generate a persistent HTML report:

```bash
./mvnw allure:report
```

Generate and open an interactive report:

```bash
./mvnw allure:serve
```

Allure results are stored under:

`target/allure-results/`

Reports include:

- Test execution status and duration
- Assertion failures and stack traces
- API request and response attachments
- HTTP status codes and response times
- UI failure screenshots
- Setup and teardown execution details

### Logging

SLF4J and Logback provide centralized execution logging.

Log file:

`target/logs/automation.log`

Logs include browser lifecycle events, API requests, response
status codes, response times, payloads and cleanup activities.

Generated reports, screenshots and logs are excluded from
version control.

## Execution Results

The complete suite was successfully executed during development.

| Metric      | Result |
|-------------|--------|
| Total tests | 7      |
| Passed      | 7      |
| Failed      | 0      |
| Skipped     | 0      |

API, UI, smoke, regression and framework groups were also
executed independently.

### Allure Execution Report

All seven automated tests passed successfully during local execution.

![Allure Execution Report](docs/evidence/allure-report1.png)

## Application Findings

Detailed findings are documented in
[BUG_REPORTS.md](docs/BUG_REPORTS.md).

| ID      | Finding                                                                     | Severity |
|---------|-----------------------------------------------------------------------------|----------|
| BUG-001 | Booking creation timestamp precision differs between POST and GET responses | Low      |
| BUG-002 | Success notification can temporarily obstruct navigation                    | Low      |

These findings were observed during automation development.
Potential root causes and proposed improvements are documented
in the defect reports.

## Assumptions and Known Limitations

- The application runs locally without authentication.
- Chrome is the supported browser for this assessment.
- Tests execute sequentially to minimize resource consumption.
- API response structure is validated through field assertions
  and typed models rather than full JSON Schema validation.
- A one-microsecond timestamp tolerance accommodates the
  observed precision difference between API responses.
- Historical test records remain in the application database.
- Cancellation API cleanup could be improved for failures
  occurring before the cancellation step.
- UI failure screenshots are captured during teardown.
- Chrome/Selenium CDP compatibility warnings were observed;
  standard WebDriver interactions remained functional.
- Dependency scanner findings remain subject to further
  security review.
- Full API payload logging is intended for synthetic test data.
  Sensitive data masking would be required in production.

## Future Improvements

Given additional time, I would prioritize:

1. **Risk-based coverage:** duplicate bookings, overlapping shifts,
   inactive couriers, full shifts and invalid requests.
2. **API contract testing:** JSON Schema validation and standardized
   error response verification.
3. **Test isolation:** stronger cleanup guarantees and disposable
   test environments.
4. **CI/CD integration:** automated execution and report publishing
   through GitHub Actions or Jenkins.
5. **Scalability:** parallel execution and cross-browser coverage.
6. **Reliability and security:** dependency remediation, concurrency
   testing and sensitive data masking.

The current implementation intentionally prioritizes critical
business workflows and maintainability within the assessment scope.

## Author

Vandana Chauhan

Senior Quality Engineering Assessment
