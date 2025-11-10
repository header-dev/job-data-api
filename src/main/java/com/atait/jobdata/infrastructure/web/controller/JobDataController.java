package com.atait.jobdata.infrastructure.web.controller;

import com.atait.jobdata.application.dto.JobDataResponse;
import com.atait.jobdata.application.mapper.JobDataMapper;
import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;
import com.atait.jobdata.domain.usecase.GetJobDataUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST Controller for job data queries
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class JobDataController {

    private final GetJobDataUseCase getJobDataUseCase;
    private final JobDataMapper jobDataMapper;

    /**
     * GET /api/v1/job_data
     * Query job data with optional filters
     *
     * Supported query parameters:
     * - fields: Comma-separated list of fields to return (e.g., fields=job_title,salary,gender)
     * - job_title: Filter by job title (contains, case-insensitive)
     * - salary[gte] or salary_gte: Filter by minimum salary (greater than or equal)
     * - salary[lte] or salary_lte: Filter by maximum salary (less than or equal)
     * - gender: Filter by gender (exact match, case-insensitive)
     * - employer: Filter by employer (contains, case-insensitive)
     * - location: Filter by location (contains, case-insensitive)
     * - sort: Field to sort by (job_title, salary, gender, employer, location)
     * - sort_type: Sort direction (ASC or DESC, default: ASC)
     *
     * Examples:
     * - /api/v1/job_data
     * - /api/v1/job_data?salary_gte=120000
     * - /api/v1/job_data?fields=job_title,gender,salary
     * - /api/v1/job_data?sort=job_title&sort_type=DESC
     * - /api/v1/job_data?job_title=engineer&gender=male&salary_gte=100000&sort=salary&sort_type=DESC
     */
    @GetMapping("/job_data")
    public ResponseEntity<List<JobDataResponse>> getJobData(
            @RequestParam(required = false) String fields,
            @RequestParam(name = "job_title", required = false) String jobTitle,
            @RequestParam(name = "salary_gte", required = false) BigDecimal salaryGte,
            @RequestParam(name = "salary_lte", required = false) BigDecimal salaryLte,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String employer,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_type", required = false, defaultValue = "ASC") String sortType
    ) {
        log.info("GET /api/v1/job_data - fields: {}, jobTitle: {}, salaryGte: {}, salaryLte: {}, gender: {}, employer: {}, location: {}, sort: {}, sortType: {}",
                fields, jobTitle, salaryGte, salaryLte, gender, employer, location, sort, sortType);

        // Parse fields
        Set<String> fieldSet = parseFields(fields);

        // Build filter
        JobDataFilter filter = JobDataFilter.builder()
                .fields(fieldSet)
                .jobTitle(jobTitle)
                .salaryGte(salaryGte)
                .salaryLte(salaryLte)
                .gender(gender)
                .employer(employer)
                .location(location)
                .sortBy(sort)
                .sortType(parseSortType(sortType))
                .build();

        // Execute use case
        List<JobData> jobDataList = getJobDataUseCase.execute(filter);

        // Convert to response DTOs
        List<JobDataResponse> response;
        if (filter.hasFieldFilter()) {
            response = jobDataList.stream()
                    .map(job -> jobDataMapper.toResponse(job, fieldSet))
                    .collect(Collectors.toList());
        } else {
            response = jobDataList.stream()
                    .map(jobDataMapper::toResponse)
                    .collect(Collectors.toList());
        }

        log.info("Returning {} job data records", response.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Parse comma-separated fields string into a set
     */
    private Set<String> parseFields(String fields) {
        if (fields == null || fields.trim().isEmpty()) {
            return null;
        }

        return Arrays.stream(fields.split(","))
                .map(String::trim)
                .filter(f -> !f.isEmpty())
                .collect(Collectors.toSet());
    }

    /**
     * Parse sort type string to enum
     */
    private JobDataFilter.SortType parseSortType(String sortType) {
        if (sortType == null || sortType.trim().isEmpty()) {
            return JobDataFilter.SortType.ASC;
        }

        try {
            return JobDataFilter.SortType.valueOf(sortType.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid sort type: {}, using ASC as default", sortType);
            return JobDataFilter.SortType.ASC;
        }
    }
}