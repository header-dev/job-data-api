package com.atait.jobdata.infrastructure.web.controller;

import com.atait.jobdata.application.dto.JobDataResponse;
import com.atait.jobdata.application.mapper.JobDataMapper;
import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;
import com.atait.jobdata.domain.usecase.GetJobDataUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JobDataController Tests")
class JobDataControllerTest {

    @Mock
    private GetJobDataUseCase getJobDataUseCase;

    private JobDataMapper jobDataMapper;

    private JobDataController controller;

    private List<JobData> mockJobDataList;

    @BeforeEach
    void setUp() {
        jobDataMapper = new JobDataMapper();
        controller = new JobDataController(getJobDataUseCase, jobDataMapper);

        // Setup mock data
        mockJobDataList = Arrays.asList(
                JobData.builder()
                        .timestamp("3/21/2016 12:54:49")
                        .employer("Tech Corp")
                        .location("San Francisco, CA")
                        .jobTitle("Software Developer")
                        .yearsAtEmployer("5")
                        .yearsOfExperience("10")
                        .salary(new BigDecimal("120000"))
                        .signingBonus("5000")
                        .annualBonus("10000")
                        .annualStockValueBonus("5000 shares")
                        .gender("Male")
                        .additionalComments("")
                        .build(),
                JobData.builder()
                        .timestamp("3/21/2016 12:58:52")
                        .employer("Data Inc")
                        .location("New York, NY")
                        .jobTitle("Systems Engineer")
                        .yearsAtEmployer("2")
                        .yearsOfExperience("13")
                        .salary(new BigDecimal("125000"))
                        .signingBonus("3000")
                        .annualBonus("8000")
                        .annualStockValueBonus("3000 shares")
                        .gender("Female")
                        .additionalComments("Great company")
                        .build()
        );
    }

    @Test
    @DisplayName("Should return all job data when no parameters provided")
    void shouldReturnAllJobDataWhenNoParametersProvided() {
        // Given
        when(getJobDataUseCase.execute(any())).thenReturn(mockJobDataList);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, null, null, null, null, null, null, null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should filter by job title")
    void shouldFilterByJobTitle() {
        // Given
        List<JobData> filteredData = Arrays.asList(mockJobDataList.get(0));
        when(getJobDataUseCase.execute(any())).thenReturn(filteredData);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, "Developer", null, null, null, null, null, null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getJobTitle()).isEqualTo("Software Developer");

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should filter by salary greater than or equal")
    void shouldFilterBySalaryGte() {
        // Given
        when(getJobDataUseCase.execute(any())).thenReturn(mockJobDataList);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, null, new BigDecimal("120000"), null, null, null, null, null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should filter by gender")
    void shouldFilterByGender() {
        // Given
        List<JobData> filteredData = Arrays.asList(mockJobDataList.get(1));
        when(getJobDataUseCase.execute(any())).thenReturn(filteredData);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, null, null, null, "Female", null, null, null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getGender()).isEqualTo("Female");

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should return only specified fields when fields parameter provided")
    void shouldReturnOnlySpecifiedFieldsWhenFieldsParameterProvided() {
        // Given
        when(getJobDataUseCase.execute(any())).thenReturn(mockJobDataList);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                "job_title,salary,gender", null, null, null, null, null, null, null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);

        JobDataResponse firstResponse = response.getBody().get(0);
        assertThat(firstResponse.getJobTitle()).isNotNull();
        assertThat(firstResponse.getSalary()).isNotNull();
        assertThat(firstResponse.getGender()).isNotNull();
        assertThat(firstResponse.getEmployer()).isNull();
        assertThat(firstResponse.getLocation()).isNull();

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should sort by job title descending")
    void shouldSortByJobTitleDescending() {
        // Given
        when(getJobDataUseCase.execute(any())).thenReturn(mockJobDataList);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, null, null, null, null, null, null, "job_title", "DESC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should handle multiple filters and sorting")
    void shouldHandleMultipleFiltersAndSorting() {
        // Given
        List<JobData> filteredData = Arrays.asList(mockJobDataList.get(0));
        when(getJobDataUseCase.execute(any())).thenReturn(filteredData);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                "job_title,salary,gender",
                "Developer",
                new BigDecimal("100000"),
                null,
                "Male",
                null,
                null,
                "salary",
                "DESC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should return empty list when no data matches filter")
    void shouldReturnEmptyListWhenNoDataMatchesFilter() {
        // Given
        when(getJobDataUseCase.execute(any())).thenReturn(Arrays.asList());

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, "NonExistent", null, null, null, null, null, null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEmpty();

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should filter by employer")
    void shouldFilterByEmployer() {
        // Given
        List<JobData> filteredData = Arrays.asList(mockJobDataList.get(0));
        when(getJobDataUseCase.execute(any())).thenReturn(filteredData);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, null, null, null, null, "Tech", null, null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should filter by location")
    void shouldFilterByLocation() {
        // Given
        List<JobData> filteredData = Arrays.asList(mockJobDataList.get(0));
        when(getJobDataUseCase.execute(any())).thenReturn(filteredData);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, null, null, null, null, null, "San Francisco", null, "ASC"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);

        verify(getJobDataUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("Should use ASC as default sort type when invalid sort type provided")
    void shouldUseAscAsDefaultSortTypeWhenInvalidSortTypeProvided() {
        // Given
        when(getJobDataUseCase.execute(any())).thenReturn(mockJobDataList);

        // When
        ResponseEntity<List<JobDataResponse>> response = controller.getJobData(
                null, null, null, null, null, null, null, "salary", "INVALID"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        verify(getJobDataUseCase, times(1)).execute(any());
    }
}