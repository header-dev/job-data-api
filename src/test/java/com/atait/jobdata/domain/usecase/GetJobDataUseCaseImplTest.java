package com.atait.jobdata.domain.usecase;

import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;
import com.atait.jobdata.domain.repository.JobDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetJobDataUseCase Tests")
class GetJobDataUseCaseImplTest {
    
    @Mock
    private JobDataRepository jobDataRepository;
    
    private GetJobDataUseCaseImpl useCase;
    
    private List<JobData> mockJobDataList;
    
    @BeforeEach
    void setUp() {
        useCase = new GetJobDataUseCaseImpl(jobDataRepository);
        
        // Setup mock data
        mockJobDataList = Arrays.asList(
                JobData.builder()
                        .jobTitle("Software Developer")
                        .salary(new BigDecimal("120000"))
                        .gender("Male")
                        .employer("Tech Corp")
                        .build(),
                JobData.builder()
                        .jobTitle("Systems Engineer")
                        .salary(new BigDecimal("125000"))
                        .gender("Female")
                        .employer("Data Inc")
                        .build()
        );
    }
    
    @Test
    @DisplayName("Should return all job data when filter is null")
    void shouldReturnAllJobDataWhenFilterIsNull() {
        // Given
        when(jobDataRepository.findAll()).thenReturn(mockJobDataList);
        
        // When
        List<JobData> result = useCase.execute(null);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(mockJobDataList);
        
        verify(jobDataRepository, times(1)).findAll();
        verify(jobDataRepository, never()).findWithFilter(any());
    }
    
    @Test
    @DisplayName("Should return filtered job data when filter is provided")
    void shouldReturnFilteredJobDataWhenFilterIsProvided() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .jobTitle("Developer")
                .salaryGte(new BigDecimal("100000"))
                .build();
        
        List<JobData> filteredData = Arrays.asList(mockJobDataList.get(0));
        when(jobDataRepository.findWithFilter(filter)).thenReturn(filteredData);
        
        // When
        List<JobData> result = useCase.execute(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getJobTitle()).isEqualTo("Software Developer");
        
        verify(jobDataRepository, times(1)).findWithFilter(filter);
        verify(jobDataRepository, never()).findAll();
    }
    
    @Test
    @DisplayName("Should return empty list when no data matches filter")
    void shouldReturnEmptyListWhenNoDataMatchesFilter() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .jobTitle("NonExistent")
                .build();
        
        when(jobDataRepository.findWithFilter(filter)).thenReturn(Arrays.asList());
        
        // When
        List<JobData> result = useCase.execute(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        
        verify(jobDataRepository, times(1)).findWithFilter(filter);
    }
    
    @Test
    @DisplayName("Should handle filter with multiple criteria")
    void shouldHandleFilterWithMultipleCriteria() {
        // Given
        JobDataFilter filter = JobDataFilter.builder()
                .jobTitle("Engineer")
                .salaryGte(new BigDecimal("120000"))
                .gender("Female")
                .build();
        
        List<JobData> filteredData = Arrays.asList(mockJobDataList.get(1));
        when(jobDataRepository.findWithFilter(filter)).thenReturn(filteredData);
        
        // When
        List<JobData> result = useCase.execute(filter);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getJobTitle()).isEqualTo("Systems Engineer");
        assertThat(result.get(0).getGender()).isEqualTo("Female");
        
        verify(jobDataRepository, times(1)).findWithFilter(filter);
    }
}
