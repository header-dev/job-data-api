package com.atait.jobdata.domain.entity;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Value object representing job data filter criteria
 */
@Data
@Builder
public class JobDataFilter {
    
    // Field filtering
    private Set<String> fields;
    
    // Attribute filtering
    private String jobTitle;
    private BigDecimal salaryGte;  // Greater than or equal
    private BigDecimal salaryLte;  // Less than or equal
    private String gender;
    private String employer;
    private String location;
    
    // Sorting
    private String sortBy;
    private SortType sortType;
    
    public enum SortType {
        ASC, DESC
    }
    
    public boolean hasFieldFilter() {
        return fields != null && !fields.isEmpty();
    }
    
    public boolean hasSorting() {
        return sortBy != null && !sortBy.isEmpty();
    }
}
