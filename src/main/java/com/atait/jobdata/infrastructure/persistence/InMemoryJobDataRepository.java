package com.atait.jobdata.infrastructure.persistence;

import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;
import com.atait.jobdata.domain.repository.JobDataRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory implementation of JobDataRepository
 * Loads data from JSON file and provides filtering capabilities
 */
@Slf4j
@Repository
public class InMemoryJobDataRepository implements JobDataRepository {

    @Value("${job.data.file.path:classpath:salary_survey.json}")
    private String dataFilePath;

    private final ObjectMapper objectMapper;
    private List<JobData> jobDataList = new ArrayList<>();

    public InMemoryJobDataRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        loadJobData();
    }

    /**
     * Load job data from JSON file
     */
    private void loadJobData() {
        try {
            log.info("Loading job data from: {}", dataFilePath);

            // Configure ObjectMapper to handle special characters
            objectMapper.configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
            objectMapper.configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER, true);

            // Read JSON file
            File file = new File(dataFilePath.replace("classpath:", "src/main/resources/"));

            // If file doesn't exist in src/main/resources, try absolute path
            if (!file.exists()) {
                file = new File(dataFilePath.replace("classpath:", ""));
            }

            List<Map<String, String>> rawData = objectMapper.readValue(
                    file,
                    new TypeReference<List<Map<String, String>>>() {}
            );

            // Convert to JobData entities
            jobDataList = rawData.stream()
                    .map(this::convertToJobData)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            log.info("Successfully loaded {} job data records", jobDataList.size());

        } catch (IOException e) {
            log.error("Failed to load job data from file: {}", dataFilePath, e);
            log.error("Error details: {}", e.getMessage());
            jobDataList = new ArrayList<>();
        }
    }

    /**
     * Convert raw map data to JobData entity
     */
    private JobData convertToJobData(Map<String, String> data) {
        try {
            return JobData.builder()
                    .timestamp(data.get("Timestamp"))
                    .employer(data.get("Employer"))
                    .location(data.get("Location"))
                    .jobTitle(data.get("Job Title"))
                    .yearsAtEmployer(data.get("Years at Employer"))
                    .yearsOfExperience(data.get("Years of Experience"))
                    .salary(parseSalary(data.get("Salary")))
                    .signingBonus(data.get("Signing Bonus"))
                    .annualBonus(data.get("Annual Bonus"))
                    .annualStockValueBonus(data.get("Annual Stock Value/Bonus"))
                    .gender(data.get("Gender"))
                    .additionalComments(data.get("Additional Comments"))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to convert job data: {}", data, e);
            return null;
        }
    }

    /**
     * Parse salary string to BigDecimal
     * Handles formats: "122000", "83,000", etc.
     */
    private BigDecimal parseSalary(String salaryStr) {
        if (salaryStr == null || salaryStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            // Remove commas and other non-numeric characters except decimal point
            String cleaned = salaryStr.replaceAll("[^0-9.]", "");
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            log.warn("Failed to parse salary: {}", salaryStr);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public List<JobData> findAll() {
        return new ArrayList<>(jobDataList);
    }

    @Override
    public List<JobData> findWithFilter(JobDataFilter filter) {
        if (filter == null) {
            return findAll();
        }

        return jobDataList.stream()
                .filter(job -> matchesFilter(job, filter))
                .sorted(getComparator(filter))
                .collect(Collectors.toList());
    }

    /**
     * Check if job data matches filter criteria
     */
    private boolean matchesFilter(JobData job, JobDataFilter filter) {
        // Job title filter (case-insensitive contains)
        if (filter.getJobTitle() != null && !filter.getJobTitle().isEmpty()) {
            if (job.getJobTitle() == null ||
                    !job.getJobTitle().toLowerCase().contains(filter.getJobTitle().toLowerCase())) {
                return false;
            }
        }

        // Salary greater than or equal
        if (filter.getSalaryGte() != null) {
            if (job.getSalary() == null || job.getSalary().compareTo(filter.getSalaryGte()) < 0) {
                return false;
            }
        }

        // Salary less than or equal
        if (filter.getSalaryLte() != null) {
            if (job.getSalary() == null || job.getSalary().compareTo(filter.getSalaryLte()) > 0) {
                return false;
            }
        }

        // Gender filter (case-insensitive exact match)
        if (filter.getGender() != null && !filter.getGender().isEmpty()) {
            if (job.getGender() == null ||
                    !job.getGender().equalsIgnoreCase(filter.getGender())) {
                return false;
            }
        }

        // Employer filter (case-insensitive contains)
        if (filter.getEmployer() != null && !filter.getEmployer().isEmpty()) {
            if (job.getEmployer() == null ||
                    !job.getEmployer().toLowerCase().contains(filter.getEmployer().toLowerCase())) {
                return false;
            }
        }

        // Location filter (case-insensitive contains)
        if (filter.getLocation() != null && !filter.getLocation().isEmpty()) {
            if (job.getLocation() == null ||
                    !job.getLocation().toLowerCase().contains(filter.getLocation().toLowerCase())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Get comparator for sorting
     */
    private Comparator<JobData> getComparator(JobDataFilter filter) {
        if (!filter.hasSorting()) {
            return (a, b) -> 0; // No sorting
        }

        Comparator<JobData> comparator;

        switch (filter.getSortBy().toLowerCase()) {
            case "job_title":
            case "jobtitle":
                comparator = Comparator.comparing(
                        JobData::getJobTitle,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                );
                break;
            case "salary":
                comparator = Comparator.comparing(
                        JobData::getSalary,
                        Comparator.nullsLast(Comparator.naturalOrder())
                );
                break;
            case "gender":
                comparator = Comparator.comparing(
                        JobData::getGender,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                );
                break;
            case "employer":
                comparator = Comparator.comparing(
                        JobData::getEmployer,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                );
                break;
            case "location":
                comparator = Comparator.comparing(
                        JobData::getLocation,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                );
                break;
            default:
                return (a, b) -> 0;
        }

        // Apply DESC if needed
        if (filter.getSortType() == JobDataFilter.SortType.DESC) {
            comparator = comparator.reversed();
        }

        return comparator;
    }
}