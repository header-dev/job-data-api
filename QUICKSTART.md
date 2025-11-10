# Quick Start Guide

## Prerequisites

Make sure you have installed:
- ☕ Java 17 or higher
- 📦 Maven or Gradle (or use provided wrapper)
- 🔧 Your favorite IDE (IntelliJ IDEA, Eclipse, VS Code)

## Step 1: Download or Clone

Download the source code or clone from Git repository.

```bash
cd job-data-api
```

## Step 2: Build the Project

### Option A: Using Gradle Wrapper (Recommended)

```bash
# Unix/Linux/Mac
./gradlew clean build

# Windows
gradlew.bat clean build
```

### Option B: Using installed Gradle

```bash
gradle clean build
```

### Option C: Using IDE

1. Open the project in your IDE
2. Wait for Gradle to sync
3. Run Build from IDE menu

## Step 3: Run the Application

### Option A: Using Gradle

```bash
# Unix/Linux/Mac
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

### Option B: Using Java

```bash
java -jar build/libs/job-data-api-1.0.0.jar
```

### Option C: Using IDE

1. Find `JobDataApiApplication.java`
2. Right-click → Run

## Step 4: Test the API

### Using Browser

Open your browser and visit:
```
http://localhost:8080/api/v1/job_data
```

### Using curl

```bash
# Get all job data
curl http://localhost:8080/api/v1/job_data

# Filter by salary
curl "http://localhost:8080/api/v1/job_data?salary[gte]=120000"

# Get specific fields
curl "http://localhost:8080/api/v1/job_data?fields=job_title,salary,gender"
```

### Using Postman

1. Create a new GET request
2. URL: `http://localhost:8080/api/v1/job_data`
3. Add query parameters as needed
4. Click Send

## Step 5: Run Tests

```bash
# Run all tests
./gradlew test

# Run tests with coverage report
./gradlew test jacocoTestReport

# View test report
open build/reports/tests/test/index.html
```

## Quick API Examples

### 1. Get All Data
```bash
curl "http://localhost:8080/api/v1/job_data"
```

### 2. Filter by Job Title
```bash
curl "http://localhost:8080/api/v1/job_data?job_title=engineer"
```

### 3. Filter by Salary Range
```bash
curl "http://localhost:8080/api/v1/job_data?salary[gte]=100000&salary[lte]=150000"
```

### 4. Filter by Gender
```bash
curl "http://localhost:8080/api/v1/job_data?gender=Male"
```

### 5. Sort by Salary (Descending)
```bash
curl "http://localhost:8080/api/v1/job_data?sort=salary&sort_type=DESC"
```

### 6. Get Specific Fields Only
```bash
curl "http://localhost:8080/api/v1/job_data?fields=job_title,salary,gender"
```

### 7. Complex Query
```bash
curl "http://localhost:8080/api/v1/job_data?job_title=developer&salary[gte]=120000&sort=salary&sort_type=DESC&fields=job_title,employer,salary"
```

## Expected Output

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

## Troubleshooting

### Port 8080 already in use

Change the port in `application.yml`:
```yaml
server:
  port: 8081
```

### Java version error

Check your Java version:
```bash
java -version
```

Make sure it's Java 17 or higher.

### Build fails

Clean and rebuild:
```bash
./gradlew clean build --refresh-dependencies
```

### Tests fail

Run tests with more details:
```bash
./gradlew test --info
```

## Project Structure

```
job-data-api/
├── src/
│   ├── main/
│   │   ├── java/com/atait/jobdata/
│   │   │   ├── domain/           # Business logic
│   │   │   ├── application/      # Use cases
│   │   │   └── infrastructure/   # External concerns
│   │   └── resources/
│   │       ├── application.yml
│   │       └── salary_survey.json
│   └── test/                     # Unit tests
├── build.gradle
├── README.md
├── ARCHITECTURE.md
└── API_EXAMPLES.md
```

## Next Steps

1. 📖 Read [README.md](README.md) for full documentation
2. 🏗️ Read [ARCHITECTURE.md](ARCHITECTURE.md) to understand Clean Architecture
3. 📝 Read [API_EXAMPLES.md](API_EXAMPLES.md) for more API examples
4. 🧪 Run tests: `./gradlew test`
5. 📊 Check test coverage: Open `build/reports/tests/test/index.html`

## Need Help?

- Check the logs in console for errors
- Review the test cases for usage examples
- Refer to API_EXAMPLES.md for detailed API documentation

## Happy Testing! 🎉

The API is now ready to use. Try the examples above and explore the Clean Architecture implementation.
