package com.atait.jobdata.infrastructure.persistence;

import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("InMemoryJobDataRepository Tests")
class InMemoryJobDataRepositoryTest {
    
    private InMemoryJobDataRepository repository;
    
    @BeforeEach
    void setUp() {
        repository = new InMemoryJobDataRepository(new ObjectMapper());
        
        // Inject mock data directly instead of loading from file
        List<JobData> mockData = Arrays.asList(
                JobData.builder()
                        .timestamp("3/21/2016 12:54:49")
                        .employer("Tech Corp")
                        .location("San Francisco, CA")
                        .jobTitle("Software Developer")
                        .yearsAtEmployer("5")
                        .yearsOfExperience("10")
                        .salary(new BigDecimal("120000"))
                        .gender("Male")
                        .build(),
                JobData.builder()
                        .timestamp("3/21/2016 12:58:52")
                        .employer("Data Inc")
                        .location("New York, NY")
                        .jobTitle("Systems Engineer")
                        .yearsAtEmployer("2")
                        .yearsOfExperience("13")
                        .salary(new BigDecimal("125000"))
                        .gender("Female")
                        .build(),
                JobData.builder()
                        .timestamp("3/21/2016 12:59:00")
                        .employer("Web Solutions")
                        .location("Austin, TX")
                        .jobTitle("Senior Developer")
                        .yearsAtEmployer("8")
                        .yearsOfExperience("15")
                        .salary(new BigDecimal("150000"))
                        .gender("Male")
                        .build(),
                JobData.builder()
                        .timestamp("3/21/2016 13:00:00")
                        .employer("Cloud Services")
                        .location("Seattle, WA")
                        .jobTitle("DevOps Engineer")
                        .yearsAtEmployer("3")
                        .yearsOfExperience("8")
                        .salary(new BigDecimal("110000"))
                        .gender("Female")
                        .build()
        );
        
        ReflectionTestUtils.setField(repository, "jobDataList", mockData);
    }
    
    @Test
    @DisplayName("Should return all job data when calling findAll")
    void shouldReturnAllJobDataWhenCallingFindAll() {
        // When
        List<JobData> result = repository.findAll();
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(4);
    }
    
    @Test
    @DisplayName("Should filter by job title")
    void shouldFilterByJobTitle() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .jobTitle("Developer")
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(job -> 
                job.getJobTitle().toLowerCase().contains("developer"));
    }
    
    @Test
    @DisplayName("Should filter by salary greater than or equal")
    void shouldFilterBySalaryGte() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .salaryGte(new BigDecimal("120000"))
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result).allMatch(job -> 
                job.getSalary().compareTo(new BigDecimal("120000")) >= 0);
    }
    
    @Test
    @DisplayName("Should filter by salary less than or equal")
    void shouldFilterBySalaryLte() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .salaryLte(new BigDecimal("120000"))
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(job -> 
                job.getSalary().compareTo(new BigDecimal("120000")) <= 0);
    }
    
    @Test
    @DisplayName("Should filter by gender")
    void shouldFilterByGender() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .gender("Female")
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(job -> "Female".equalsIgnoreCase(job.getGender()));
    }
    
    @Test
    @DisplayName("Should filter by multiple criteria")
    void shouldFilterByMultipleCriteria() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .jobTitle("Engineer")
                .salaryGte(new BigDecimal("120000"))
                .gender("Female")
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getJobTitle()).isEqualTo("Systems Engineer");
        assertThat(result.get(0).getGender()).isEqualTo("Female");
        assertThat(result.get(0).getSalary()).isGreaterThanOrEqualTo(new BigDecimal("120000"));
    }
    
    @Test
    @DisplayName("Should sort by salary ascending")
    void shouldSortBySalaryAscending() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .sortBy("salary")
                .sortType(JobDataFilter.SortType.ASC)
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(4);
        assertThat(result.get(0).getSalary()).isEqualTo(new BigDecimal("110000"));
        assertThat(result.get(3).getSalary()).isEqualTo(new BigDecimal("150000"));
    }
    
    @Test
    @DisplayName("Should sort by salary descending")
    void shouldSortBySalaryDescending() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .sortBy("salary")
                .sortType(JobDataFilter.SortType.DESC)
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(4);
        assertThat(result.get(0).getSalary()).isEqualTo(new BigDecimal("150000"));
        assertThat(result.get(3).getSalary()).isEqualTo(new BigDecimal("110000"));
    }
    
    @Test
    @DisplayName("Should sort by job title ascending")
    void shouldSortByJobTitleAscending() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .sortBy("job_title")
                .sortType(JobDataFilter.SortType.ASC)
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(4);
        assertThat(result.get(0).getJobTitle()).isEqualTo("DevOps Engineer");
        assertThat(result.get(3).getJobTitle()).isEqualTo("Systems Engineer");
    }
    
    @Test
    @DisplayName("Should filter by employer")
    void shouldFilterByEmployer() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .employer("Tech")
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmployer()).contains("Tech");
    }
    
    @Test
    @DisplayName("Should filter by location")
    void shouldFilterByLocation() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .location("CA")
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLocation()).contains("CA");
    }
    
    @Test
    @DisplayName("Should return empty list when no data matches filter")
    void shouldReturnEmptyListWhenNoDataMatchesFilter() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .jobTitle("NonExistentJob")
                .build();
        
        // When
        List<JobData> result = repository.findWithFilter(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }
    
    @Test
    @DisplayName("Should return all data when filter is null")
    void shouldReturnAllDataWhenFilterIsNull() {
        // When
        List<JobData> result = repository.findWithFilter(null);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(4);
    }
}
