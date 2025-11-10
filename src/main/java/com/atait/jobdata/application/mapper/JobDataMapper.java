package com.atait.jobdata.application.mapper;

import com.atait.jobdata.application.dto.JobDataResponse;
import com.atait.jobdata.domain.entity.JobData;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Mapper to convert between domain entities and DTOs
 */
@Component
public class JobDataMapper {

    /**
     * Convert JobData entity to JobDataResponse DTO
     */
    public JobDataResponse toResponse(JobData jobData) {
        if (jobData == null) {
            return null;
        }

        return JobDataResponse.builder()
                .timestamp(jobData.getTimestamp())
                .employer(jobData.getEmployer())
                .location(jobData.getLocation())
                .jobTitle(jobData.getJobTitle())
                .yearsAtEmployer(jobData.getYearsAtEmployer())
                .yearsOfExperience(jobData.getYearsOfExperience())
                .salary(jobData.getSalary())
                .signingBonus(jobData.getSigningBonus())
                .annualBonus(jobData.getAnnualBonus())
                .annualStockValueBonus(jobData.getAnnualStockValueBonus())
                .gender(jobData.getGender())
                .additionalComments(jobData.getAdditionalComments())
                .build();
    }

    /**
     * Convert JobData entity to JobDataResponse with field filtering
     */
    public JobDataResponse toResponse(JobData jobData, Set<String> fields) {
        if (jobData == null) {
            return null;
        }

        if (fields == null || fields.isEmpty()) {
            return toResponse(jobData);
        }

        JobDataResponse.JobDataResponseBuilder builder = JobDataResponse.builder();

        // Only include requested fields
        if (fields.contains("timestamp")) {
            builder.timestamp(jobData.getTimestamp());
        }
        if (fields.contains("employer")) {
            builder.employer(jobData.getEmployer());
        }
        if (fields.contains("location")) {
            builder.location(jobData.getLocation());
        }
        if (fields.contains("job_title")) {
            builder.jobTitle(jobData.getJobTitle());
        }
        if (fields.contains("years_at_employer")) {
            builder.yearsAtEmployer(jobData.getYearsAtEmployer());
        }
        if (fields.contains("years_of_experience")) {
            builder.yearsOfExperience(jobData.getYearsOfExperience());
        }
        if (fields.contains("salary")) {
            builder.salary(jobData.getSalary());
        }
        if (fields.contains("signing_bonus")) {
            builder.signingBonus(jobData.getSigningBonus());
        }
        if (fields.contains("annual_bonus")) {
            builder.annualBonus(jobData.getAnnualBonus());
        }
        if (fields.contains("annual_stock_value_bonus")) {
            builder.annualStockValueBonus(jobData.getAnnualStockValueBonus());
        }
        if (fields.contains("gender")) {
            builder.gender(jobData.getGender());
        }
        if (fields.contains("additional_comments")) {
            builder.additionalComments(jobData.getAdditionalComments());
        }

        return builder.build();
    }
}