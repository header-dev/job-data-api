# Quick Start Guide (Updated with Docker Instructions)

## Prerequisites

Make sure you have installed:

* ☕ Java 17 or higher
* 📦 Maven or Gradle (or use provided wrapper)
* 🔧 Your favorite IDE (IntelliJ IDEA, Eclipse, VS Code)
* 🐳 Docker (optional, for running via container)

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

---

# 🐳 Step 4: Run with Docker (New Section)

## 4.1 Build Docker Image

```bash
docker build -t job-data-api:1.0 .
```

Build with multiple tags:

```bash
docker build -t job-data-api:1.0 -t job-data-api:latest .
```

## 4.2 Run Docker Container

### Basic run

```bash
docker run -p 8080:8080 job-data-api:1.0
```

### Recommended run (detached + auto-restart + container name)

```bash
docker run -d \
  --name job-data-api \
  --restart unless-stopped \
  -p 8080:8080 \
  job-data-api:1.0
```

## 4.3 Check Logs

```bash
docker logs -f job-data-api
```

## 4.4 Stop Container

```bash
docker stop job-data-api
```

## 4.5 Remove Container

```bash
docker rm job-data-api
```

---

## Step 5: Test the API

### Using Browser

Open your browser and visit:

```
http://localhost:8080/api/v1/job_data
```

### Using curl

```bash
# Get all job data
curl http://localhost:8080/api/v1/job_data
```

Filter examples:

```bash
curl "http://localhost:8080/api/v1/job_data?salary_gte=120000"
curl "http://localhost:8080/api/v1/job_data?fields=job_title,salary,gender"
```

### Using Postman

1. Create a new GET request
2. URL: `http://localhost:8080/api/v1/job_data`
3. Add query parameters as needed
4. Click Send

---

## Step 6: Run Tests

```bash
./gradlew test
./gradlew test jacocoTestReport
```

Open test report:

```
build/reports/tests/test/index.html
```

---

## Troubleshooting

### Port 8080 already in use

Change the port in `application.yml`:

```yaml
server:
  port: 8081
```

### Java version error

Check Java version:

```bash
java -version
```

### Build fails

```bash
./gradlew clean build --refresh-dependencies
```

### Tests fail

```bash
./gradlew test --info
```

---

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

---

## Next Steps

* Read README.md for full documentation
* Check ARCHITECTURE.md for Clean Architecture details
* Explore more examples in API_EXAMPLES.md
* Run tests with coverage

## Happy Coding & Dockerizing! 🎉
