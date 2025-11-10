package com.atait.jobdata.domain.usecase;

import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;

import java.util.List;

/**
 * Use case interface for retrieving job data
 */
public interface GetJobDataUseCase {
    
    /**
     * Execute the use case to get filtered job data
     * @param filter Filter criteria
     * @return List of filtered job data
     */
    List<JobData> execute(JobDataFilter filter);
}
