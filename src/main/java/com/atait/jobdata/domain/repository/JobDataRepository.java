package com.atait.jobdata.domain.repository;

import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;

import java.util.List;

/**
 * Repository interface for job data operations (Domain layer)
 */
public interface JobDataRepository {
    
    /**
     * Find all job data
     * @return List of all job data
     */
    List<JobData> findAll();
    
    /**
     * Find job data with filtering
     * @param filter Filter criteria
     * @return Filtered list of job data
     */
    List<JobData> findWithFilter(JobDataFilter filter);
}
