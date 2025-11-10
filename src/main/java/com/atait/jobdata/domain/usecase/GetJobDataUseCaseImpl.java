package com.atait.jobdata.domain.usecase;

import com.atait.jobdata.domain.entity.JobData;
import com.atait.jobdata.domain.entity.JobDataFilter;
import com.atait.jobdata.domain.repository.JobDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of GetJobDataUseCase
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetJobDataUseCaseImpl implements GetJobDataUseCase {
    
    private final JobDataRepository jobDataRepository;
    
    @Override
    public List<JobData> execute(JobDataFilter filter) {
        log.debug("Executing GetJobDataUseCase with filter: {}", filter);
        
        if (filter == null) {
            log.debug("No filter provided, returning all job data");
            return jobDataRepository.findAll();
        }
        
        List<JobData> result = jobDataRepository.findWithFilter(filter);
        log.debug("Found {} job data records", result.size());
        
        return result;
    }
}
