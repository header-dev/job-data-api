package com.atait.jobdata.infrastructure.web.controller;

import com.atait.jobdata.application.dto.JobDataResponse;
import com.atait.jobdata.application.mapper.JobDataMapper;
import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;
import com.atait.jobdata.domain.usecase.GetJobDataUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Job Data", description = "APIs for querying job salary survey data with filtering, sorting, and field selection")
public class JobDataController {

    private final GetJobDataUseCase getJobDataUseCase;
    private final JobDataMapper jobDataMapper;

    @Operation(
            summary = "Query job salary data",
            description = "Retrieve job salary survey data with optional filtering, field selection, and sorting. " +
                    "Supports filtering by job title, salary range, gender, employer, and location. " +
                    "Returns 3,777+ records from industry salary survey."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved job data",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = JobDataResponse.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters (e.g., invalid salary format)",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    @GetMapping("/job_data")
    public ResponseEntity<List<JobDataResponse>> getJobData(
            @Parameter(
                    description = "Comma-separated list of fields to return. Returns only specified fields to reduce payload size.",
                    example = "job_title,salary,gender",
                    schema = @Schema(type = "string")
            )
            @RequestParam(required = false) String fields,

            @Parameter(
                    description = "Filter by job title (case-insensitive, partial match)",
                    example = "engineer"
            )
            @RequestParam(name = "job_title", required = false) String jobTitle,

            @Parameter(
                    description = "Minimum salary filter (greater than or equal)",
                    example = "120000"
            )
            @RequestParam(name = "salary_gte", required = false) BigDecimal salaryGte,

            @Parameter(
                    description = "Maximum salary filter (less than or equal)",
                    example = "150000"
            )
            @RequestParam(name = "salary_lte", required = false) BigDecimal salaryLte,

            @Parameter(
                    description = "Filter by gender (case-insensitive, exact match)",
                    example = "Male",
                    schema = @Schema(allowableValues = {"Male", "Female"})
            )
            @RequestParam(required = false) String gender,

            @Parameter(
                    description = "Filter by employer name (case-insensitive, partial match)",
                    example = "Tech"
            )
            @RequestParam(required = false) String employer,

            @Parameter(
                    description = "Filter by location (case-insensitive, partial match)",
                    example = "San Francisco"
            )
            @RequestParam(required = false) String location,

            @Parameter(
                    description = "Field name to sort results by",
                    example = "salary",
                    schema = @Schema(allowableValues = {"job_title", "salary", "gender", "employer", "location"})
            )
            @RequestParam(required = false) String sort,

            @Parameter(
                    description = "Sort direction (ascending or descending)",
                    example = "DESC",
                    schema = @Schema(allowableValues = {"ASC", "DESC"}, defaultValue = "ASC")
            )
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