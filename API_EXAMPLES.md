# API Usage Examples

## Base URL
```
http://localhost:8080/api/v1
```

## 1. Basic Queries

### Get all job data
```bash
curl -X GET "http://localhost:8080/api/v1/job_data" \
  -H "Accept: application/json"
```

**Response:**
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

## 2. Filtering Examples

### Filter by Job Title
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?job_title=engineer" \
  -H "Accept: application/json"
```

### Filter by Minimum Salary
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?salary[gte]=120000" \
  -H "Accept: application/json"
```

### Filter by Salary Range
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?salary[gte]=100000&salary[lte]=150000" \
  -H "Accept: application/json"
```

### Filter by Gender
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?gender=Female" \
  -H "Accept: application/json"
```

### Filter by Employer
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?employer=Tech" \
  -H "Accept: application/json"
```

### Filter by Location
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?location=San%20Francisco" \
  -H "Accept: application/json"
```

## 3. Field Selection (Sparse Fields)

### Get only specific fields
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?fields=job_title,salary,gender" \
  -H "Accept: application/json"
```

**Response:**
```json
[
  {
    "job_title": "Software Developer",
    "salary": 120000,
    "gender": "Male"
  }
]
```

### Minimal fields
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?fields=job_title,salary" \
  -H "Accept: application/json"
```

## 4. Sorting Examples

### Sort by Salary (Ascending)
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?sort=salary&sort_type=ASC" \
  -H "Accept: application/json"
```

### Sort by Salary (Descending)
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?sort=salary&sort_type=DESC" \
  -H "Accept: application/json"
```

### Sort by Job Title
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?sort=job_title&sort_type=ASC" \
  -H "Accept: application/json"
```

### Sort by Gender
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?sort=gender&sort_type=ASC" \
  -H "Accept: application/json"
```

## 5. Combined Queries

### Filter + Sort
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?job_title=developer&sort=salary&sort_type=DESC" \
  -H "Accept: application/json"
```

### Filter + Field Selection
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?gender=Male&fields=job_title,salary" \
  -H "Accept: application/json"
```

### Multiple Filters + Sort + Field Selection
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?job_title=engineer&gender=male&salary[gte]=100000&sort=salary&sort_type=DESC&fields=job_title,employer,salary,gender" \
  -H "Accept: application/json"
```

**Response:**
```json
[
  {
    "employer": "Data Inc",
    "job_title": "Systems Engineer",
    "salary": 125000,
    "gender": "Male"
  },
  {
    "employer": "Tech Corp",
    "job_title": "DevOps Engineer",
    "salary": 110000,
    "gender": "Male"
  }
]
```

### Complex Query Example
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?location=CA&salary[gte]=80000&salary[lte]=150000&sort=salary&sort_type=DESC&fields=job_title,employer,location,salary" \
  -H "Accept: application/json"
```

## 6. Testing with Postman

### Import into Postman

1. Create a new request
2. Method: `GET`
3. URL: `http://localhost:8080/api/v1/job_data`
4. Add query parameters as needed
5. Headers: `Accept: application/json`

### Postman Examples Collection

```json
{
  "info": {
    "name": "Job Data API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Get All Job Data",
      "request": {
        "method": "GET",
        "url": "http://localhost:8080/api/v1/job_data"
      }
    },
    {
      "name": "Filter by Salary",
      "request": {
        "method": "GET",
        "url": {
          "raw": "http://localhost:8080/api/v1/job_data?salary[gte]=120000",
          "query": [
            {
              "key": "salary[gte]",
              "value": "120000"
            }
          ]
        }
      }
    },
    {
      "name": "Sparse Fields",
      "request": {
        "method": "GET",
        "url": {
          "raw": "http://localhost:8080/api/v1/job_data?fields=job_title,salary,gender",
          "query": [
            {
              "key": "fields",
              "value": "job_title,salary,gender"
            }
          ]
        }
      }
    }
  ]
}
```

## 7. Testing with HTTPie

```bash
# Get all data
http GET localhost:8080/api/v1/job_data

# Filter by salary
http GET localhost:8080/api/v1/job_data salary[gte]==120000

# Sparse fields
http GET localhost:8080/api/v1/job_data fields==job_title,salary,gender

# Complex query
http GET localhost:8080/api/v1/job_data \
  job_title==engineer \
  gender==male \
  salary[gte]==100000 \
  sort==salary \
  sort_type==DESC
```

## 8. Response Status Codes

| Code | Description |
|------|-------------|
| 200 | Success - Returns filtered job data |
| 400 | Bad Request - Invalid parameters |
| 500 | Internal Server Error |

## 9. Available Fields

| Field Name | JSON Key | Type | Filterable | Sortable |
|------------|----------|------|------------|----------|
| Timestamp | `timestamp` | String | No | No |
| Employer | `employer` | String | Yes | Yes |
| Location | `location` | String | Yes | Yes |
| Job Title | `job_title` | String | Yes | Yes |
| Years at Employer | `years_at_employer` | String | No | No |
| Years of Experience | `years_of_experience` | String | No | No |
| Salary | `salary` | Number | Yes | Yes |
| Signing Bonus | `signing_bonus` | String | No | No |
| Annual Bonus | `annual_bonus` | String | No | No |
| Annual Stock Value | `annual_stock_value_bonus` | String | No | No |
| Gender | `gender` | String | Yes | Yes |
| Additional Comments | `additional_comments` | String | No | No |

## 10. Error Handling

### Invalid Parameter
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?salary[gte]=invalid"
```

### Empty Result
```bash
curl -X GET "http://localhost:8080/api/v1/job_data?salary[gte]=9999999"
```

**Response:**
```json
[]
```
