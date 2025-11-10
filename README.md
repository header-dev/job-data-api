# Job Data API

A REST API for querying job data built with Spring Boot 3.5.7 following Clean Architecture principles.

## 🏗️ Architecture

This project implements **Clean Architecture** with the following layers:

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                        │
│              (Controllers, DTOs, Mappers)                    │
├─────────────────────────────────────────────────────────────┤
│                    Application Layer                         │
│                  (Use Cases, Services)                       │
├─────────────────────────────────────────────────────────────┤
│                      Domain Layer                            │
│          (Entities, Repository Interfaces)                   │
├─────────────────────────────────────────────────────────────┤
│                  Infrastructure Layer                        │
│         (Repository Implementations, Data Access)            │
└─────────────────────────────────────────────────────────────┘
```

### Project Structure

```
src/
├── main/
│   ├── java/com/atait/jobdata/
│   │   ├── domain/
│   │   │   ├── entity/           # Core business entities
│   │   │   ├── repository/       # Repository interfaces
│   │   │   └── usecase/          # Business use cases
│   │   ├── application/
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   └── mapper/           # Entity to DTO mappers
│   │   ├── infrastructure/
│   │   │   ├── persistence/      # Repository implementations
│   │   │   └── web/
│   │   │       └── controller/   # REST controllers
│   │   └── JobDataApiApplication.java
│   └── resources/
│       ├── application.yml
│       └── salary_survey.json    # Data source
└── test/                         # Unit tests (80%+ coverage)
```

## 🚀 Features

- ✅ Filter by job title, salary, gender, employer, location
- ✅ Sparse field selection (return only requested fields)
- ✅ Sort by multiple fields (ASC/DESC)
- ✅ Clean Architecture implementation
- ✅ Comprehensive unit tests (80%+ coverage)
- ✅ RESTful API design
- ✅ JSON response format

## 📋 Prerequisites

- Java 17 or higher
- Gradle 8.11
- Spring Boot 3.5.7

## 🔧 Installation & Setup

1. **Clone or download the project**

```bash
cd job-data-api
```

2. **Build the project**

```bash
./gradlew clean build
```

3. **Run the application**

```bash
./gradlew bootRun
```

The API will be available at `http://localhost:8080`

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/v1
```

### Endpoint

#### GET `/api/v1/job_data`

Query job data with optional filters and sorting.

**Query Parameters:**

| Parameter | Type | Description | Example |
|-----------|------|-------------|---------|
| `fields` | String | Comma-separated list of fields to return | `job_title,salary,gender` |
| `job_title` | String | Filter by job title (case-insensitive, contains) | `engineer` |
| `salary[gte]` | Number | Minimum salary (greater than or equal) | `120000` |
| `salary[lte]` | Number | Maximum salary (less than or equal) | `150000` |
| `gender` | String | Filter by gender (case-insensitive, exact match) | `Male` |
| `employer` | String | Filter by employer (case-insensitive, contains) | `Tech` |
| `location` | String | Filter by location (case-insensitive, contains) | `San Francisco` |
| `sort` | String | Field to sort by | `job_title`, `salary`, `gender` |
| `sort_type` | String | Sort direction (default: ASC) | `ASC`, `DESC` |

**Response Format:**

```json
[
  {
    "timestamp": "3/21/2016 12:54:49",
    "employer": "Tech Corp",
    "location": "San Francisco, CA",
    "job_title": "Software Developer",
    "years_at_employer": "5",
    "years_of_experience": "10",
    "salary": 120000,
    "signing_bonus": "5000",
    "annual_bonus": "10000",
    "annual_stock_value_bonus": "5000 shares",
    "gender": "Male",
    "additional_comments": ""
  }
]
```

### 📝 Example API Calls

#### 1. Get all job data
```bash
curl "http://localhost:8080/api/v1/job_data"
```

#### 2. Filter by minimum salary
```bash
curl "http://localhost:8080/api/v1/job_data?salary[gte]=120000"
```

#### 3. Get specific fields only
```bash
curl "http://localhost:8080/api/v1/job_data?fields=job_title,gender,salary"
```

#### 4. Sort by job title descending
```bash
curl "http://localhost:8080/api/v1/job_data?sort=job_title&sort_type=DESC"
```

#### 5. Complex query with multiple filters
```bash
curl "http://localhost:8080/api/v1/job_data?job_title=engineer&gender=male&salary[gte]=100000&sort=salary&sort_type=DESC"
```

#### 6. Filter by location and employer
```bash
curl "http://localhost:8080/api/v1/job_data?location=San%20Francisco&employer=Tech"
```

#### 7. Salary range filter
```bash
curl "http://localhost:8080/api/v1/job_data?salary[gte]=100000&salary[lte]=150000"
```

#### 8. Field selection with filters
```bash
curl "http://localhost:8080/api/v1/job_data?fields=job_title,salary&gender=Female&sort=salary&sort_type=DESC"
```

## 🧪 Testing

Run all unit tests:

```bash
./gradlew test
```

Run tests with coverage report:

```bash
./gradlew test jacocoTestReport
```

The project includes comprehensive unit tests for:
- ✅ Domain Use Cases
- ✅ Application Mappers
- ✅ Infrastructure Repository
- ✅ Web Controllers

**Test Coverage: 80%+**

### Test Reports

After running tests, view the coverage report at:
```
build/reports/tests/test/index.html
```

## 🏛️ Clean Architecture Benefits

1. **Independence of Frameworks**: Business logic doesn't depend on Spring Boot
2. **Testability**: Each layer can be tested independently
3. **Independence of UI**: Easy to change presentation layer
4. **Independence of Database**: Easy to switch data sources
5. **Separation of Concerns**: Clear boundaries between layers

### Layer Responsibilities

- **Domain Layer**: Core business logic and entities
- **Application Layer**: Application-specific business rules
- **Infrastructure Layer**: External concerns (DB, API, etc.)
- **Presentation Layer**: User interface concerns

## 📦 Dependencies

- Spring Boot 3.5.7
- Spring Web
- Jackson (JSON processing)
- Lombok (boilerplate reduction)
- JUnit 5 (testing)
- Mockito (mocking)
- AssertJ (fluent assertions)

## 🔐 Configuration

Configuration is available in `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

job:
  data:
    file:
      path: classpath:salary_survey.json
```

## 📊 Data Source

The API loads data from `src/main/resources/salary_survey.json` on startup. The data is stored in-memory for fast access.

## 🛠️ Development

### Build without tests
```bash
./gradlew build -x test
```

### Run in development mode
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

### Generate Gradle wrapper
```bash
gradle wrapper --gradle-version 8.11
```

## 📝 Design Decisions

1. **Clean Architecture**: Ensures maintainability and testability
2. **In-Memory Storage**: Fast access, suitable for read-only static data
3. **RESTful Design**: Standard HTTP methods and status codes
4. **Field Filtering**: Reduces bandwidth for clients
5. **Flexible Sorting**: Client-controlled data ordering
6. **Case-Insensitive Filters**: Better user experience

## 🚧 Future Enhancements

- [ ] Database integration (PostgreSQL/MySQL)
- [ ] Pagination support
- [ ] OpenAPI/Swagger documentation
- [ ] Rate limiting
- [ ] Caching layer
- [ ] CSV data source support
- [ ] Authentication & Authorization

## 👨‍💻 Author

ATA-IT Backend Assignment

## 📄 License

This project is for evaluation purposes as part of the ATA-IT recruitment process.
