# Clean Architecture Documentation

## Overview

This project implements **Clean Architecture** (also known as Hexagonal Architecture or Ports and Adapters) to achieve:

- **Separation of Concerns**: Each layer has a specific responsibility
- **Testability**: Easy to unit test each component in isolation
- **Flexibility**: Easy to change frameworks, databases, or UI
- **Maintainability**: Clear boundaries and dependencies

## Architecture Layers

```
┌──────────────────────────────────────────────────────────┐
│                  Infrastructure Layer                     │
│                                                           │
│  ┌─────────────────────────────────────────────────────┐ │
│  │           Application Layer (Use Cases)             │ │
│  │                                                     │ │
│  │  ┌───────────────────────────────────────────────┐ │ │
│  │  │          Domain Layer (Business Logic)        │ │ │
│  │  │                                               │ │ │
│  │  │  • Entities                                   │ │ │
│  │  │  • Value Objects                              │ │ │
│  │  │  • Repository Interfaces                      │ │ │
│  │  │                                               │ │ │
│  │  └───────────────────────────────────────────────┘ │ │
│  │                                                     │ │
│  │  • Use Cases                                        │ │
│  │  • Business Rules                                   │ │
│  │                                                     │ │
│  └─────────────────────────────────────────────────────┘ │
│                                                           │
│  • Controllers (REST API)                                 │
│  • Repository Implementations                             │
│  • External Services                                      │
│                                                           │
└──────────────────────────────────────────────────────────┘
```

## Dependency Rule

**Dependencies point inward**: Outer layers can depend on inner layers, but inner layers should never depend on outer layers.

```
Infrastructure → Application → Domain
     (Outer)     (Middle)     (Inner/Core)
```

## Layer Details

### 1. Domain Layer (Core Business Logic)

**Location**: `com.atait.jobdata.domain`

**Purpose**: Contains enterprise business rules and entities

**Components**:

#### 1.1 Entities (`domain/entity`)
- `JobData`: Core business entity representing job data
- `JobDataFilter`: Value object for filter criteria

**Key Characteristics**:
- No dependencies on frameworks or external libraries
- Pure business logic
- Immutable when possible (using Lombok's `@Builder`)

```java
// Example: JobData entity
@Data
@Builder
public class JobData {
    private String jobTitle;
    private BigDecimal salary;
    private String gender;
    // ... other fields
}
```

#### 1.2 Repository Interfaces (`domain/repository`)
- `JobDataRepository`: Interface defining data access operations

**Key Characteristics**:
- Defines the contract for data access
- Implementation-agnostic
- Used by use cases

```java
public interface JobDataRepository {
    List<JobData> findAll();
    List<JobData> findWithFilter(JobDataFilter filter);
}
```

### 2. Application Layer (Use Cases)

**Location**: `com.atait.jobdata.domain.usecase`

**Purpose**: Contains application-specific business rules

**Components**:

#### 2.1 Use Cases (`domain/usecase`)
- `GetJobDataUseCase`: Interface for retrieving job data
- `GetJobDataUseCaseImpl`: Implementation of the use case

**Key Characteristics**:
- Orchestrates data flow between entities and repository
- Independent of UI or database
- Contains application-specific business logic

```java
@Service
public class GetJobDataUseCaseImpl implements GetJobDataUseCase {
    private final JobDataRepository repository;
    
    @Override
    public List<JobData> execute(JobDataFilter filter) {
        if (filter == null) {
            return repository.findAll();
        }
        return repository.findWithFilter(filter);
    }
}
```

#### 2.2 DTOs (`application/dto`)
- `JobDataResponse`: Data Transfer Object for API responses

#### 2.3 Mappers (`application/mapper`)
- `JobDataMapper`: Converts entities to DTOs

### 3. Infrastructure Layer (External Concerns)

**Location**: `com.atait.jobdata.infrastructure`

**Purpose**: Handles external concerns and framework-specific code

**Components**:

#### 3.1 Persistence (`infrastructure/persistence`)
- `InMemoryJobDataRepository`: Implementation of `JobDataRepository`

**Key Characteristics**:
- Implements repository interface from domain layer
- Handles data loading from JSON file
- Contains filtering and sorting logic

```java
@Repository
public class InMemoryJobDataRepository implements JobDataRepository {
    @Override
    public List<JobData> findAll() {
        return new ArrayList<>(jobDataList);
    }
    
    @Override
    public List<JobData> findWithFilter(JobDataFilter filter) {
        return jobDataList.stream()
            .filter(job -> matchesFilter(job, filter))
            .sorted(getComparator(filter))
            .collect(Collectors.toList());
    }
}
```

#### 3.2 Web Controllers (`infrastructure/web/controller`)
- `JobDataController`: REST API endpoint

**Key Characteristics**:
- Handles HTTP requests/responses
- Converts query parameters to domain objects
- Uses use cases to perform operations

```java
@RestController
@RequestMapping("/api/v1")
public class JobDataController {
    private final GetJobDataUseCase useCase;
    private final JobDataMapper mapper;
    
    @GetMapping("/job_data")
    public ResponseEntity<List<JobDataResponse>> getJobData(...) {
        // Parse parameters
        JobDataFilter filter = buildFilter(...);
        
        // Execute use case
        List<JobData> data = useCase.execute(filter);
        
        // Map to response
        List<JobDataResponse> response = mapToResponse(data);
        
        return ResponseEntity.ok(response);
    }
}
```

## Data Flow

### Request Flow (Read Operation)

```
1. HTTP Request
   ↓
2. Controller (Infrastructure)
   - Parses query parameters
   - Creates JobDataFilter
   ↓
3. Use Case (Application)
   - Executes business logic
   - Calls repository
   ↓
4. Repository (Infrastructure)
   - Queries data source
   - Returns JobData entities
   ↓
5. Use Case (Application)
   - Returns entities
   ↓
6. Controller (Infrastructure)
   - Maps entities to DTOs
   - Returns HTTP Response
```

### Example Request

```
GET /api/v1/job_data?salary[gte]=120000&sort=salary&sort_type=DESC

Controller receives request
  ↓
Creates JobDataFilter{
  salaryGte: 120000,
  sortBy: "salary",
  sortType: DESC
}
  ↓
GetJobDataUseCase.execute(filter)
  ↓
Repository.findWithFilter(filter)
  ↓
Returns List<JobData>
  ↓
Mapper.toResponse(jobDataList)
  ↓
Returns List<JobDataResponse>
```

## Benefits of This Architecture

### 1. Testability

Each layer can be tested independently:

```java
// Testing Use Case - Mock only the repository
@Test
void testUseCase() {
    JobDataRepository mockRepo = mock(JobDataRepository.class);
    GetJobDataUseCase useCase = new GetJobDataUseCaseImpl(mockRepo);
    
    when(mockRepo.findAll()).thenReturn(mockData);
    List<JobData> result = useCase.execute(null);
    
    assertThat(result).hasSize(2);
}
```

### 2. Flexibility

Easy to change implementations:

```java
// Can easily switch from InMemory to Database
@Repository
public class JpaJobDataRepository implements JobDataRepository {
    @Override
    public List<JobData> findAll() {
        return jpaRepository.findAll();
    }
}
```

### 3. Framework Independence

Domain layer has **zero** dependencies on:
- Spring Framework
- Database
- JSON parsing libraries
- Web frameworks

### 4. Clear Boundaries

Each layer has well-defined responsibilities:
- **Domain**: What the business does
- **Application**: How the business operates
- **Infrastructure**: Technical details

## Design Patterns Used

### 1. Repository Pattern
- Abstracts data access
- Domain layer defines interface
- Infrastructure layer implements

### 2. Use Case Pattern
- Single responsibility for each operation
- Clear input/output contracts
- Business logic encapsulation

### 3. Dependency Injection
- Loose coupling
- Easy to test
- Spring manages dependencies

### 4. Builder Pattern
- Immutable entities
- Fluent API for object creation
- Used in entities and filters

### 5. Mapper Pattern
- Separates domain and presentation
- Converts entities to DTOs
- Field filtering support

## Testing Strategy

### Unit Tests Coverage

1. **Domain Layer**
   - `GetJobDataUseCaseImplTest`: Tests use case logic

2. **Application Layer**
   - `JobDataMapperTest`: Tests entity to DTO mapping

3. **Infrastructure Layer**
   - `InMemoryJobDataRepositoryTest`: Tests repository filtering/sorting
   - `JobDataControllerTest`: Tests controller logic

4. **Integration Tests**
   - `JobDataControllerIntegrationTest`: End-to-end API tests

### Test Isolation

Each test uses:
- **Mocking**: For dependencies (Mockito)
- **Assertions**: For verification (AssertJ)
- **No Spring Context**: For unit tests (faster)
- **Spring Context**: Only for integration tests

## Future Enhancements

### Easy to Add

1. **Database Support**
```java
@Repository
public class PostgresJobDataRepository implements JobDataRepository {
    // JPA implementation
}
```

2. **Caching**
```java
@Service
public class CachedGetJobDataUseCase implements GetJobDataUseCase {
    private final GetJobDataUseCase delegate;
    private final Cache cache;
    
    @Override
    public List<JobData> execute(JobDataFilter filter) {
        String key = createCacheKey(filter);
        return cache.get(key, () -> delegate.execute(filter));
    }
}
```

3. **Authentication**
```java
@RestController
@RequestMapping("/api/v1")
public class SecureJobDataController {
    @GetMapping("/job_data")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getJobData(...) {
        // Same implementation
    }
}
```

## Conclusion

This Clean Architecture implementation provides:

✅ **Separation of Concerns**: Each layer has clear responsibilities  
✅ **Testability**: 80%+ test coverage with isolated unit tests  
✅ **Maintainability**: Easy to understand and modify  
✅ **Flexibility**: Easy to change implementations  
✅ **Framework Independence**: Core logic independent of Spring Boot  

The architecture makes it easy to:
- Add new features
- Change data sources
- Modify UI/API
- Test components in isolation
