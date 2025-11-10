package com.atait.jobdata.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Core domain entity representing job data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobData {
    
    private String timestamp;
    private String employer;
    private String location;
    private String jobTitle;
    private String yearsAtEmployer;
    private String yearsOfExperience;
    private BigDecimal salary;
    private String signingBonus;
    private String annualBonus;
    private String annualStockValueBonus;
    private String gender;
    private String additionalComments;
    
    /**
     * Factory method to create JobData with validated salary
     */
    public static JobData create(String timestamp, String employer, String location,
                                 String jobTitle, String yearsAtEmployer, String yearsOfExperience,
                                 BigDecimal salary, String signingBonus, String annualBonus,
                                 String annualStockValueBonus, String gender, String additionalComments) {
        return JobData.builder()
                .timestamp(timestamp)
                .employer(employer)
                .location(location)
                .jobTitle(jobTitle)
                .yearsAtEmployer(yearsAtEmployer)
                .yearsOfExperience(yearsOfExperience)
                .salary(salary)
                .signingBonus(signingBonus)
                .annualBonus(annualBonus)
                .annualStockValueBonus(annualStockValueBonus)
                .gender(gender)
                .additionalComments(additionalComments)
                .build();
    }
}
