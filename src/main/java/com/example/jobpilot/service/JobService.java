package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobRequest;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.mapper.JobMapper;
import com.example.jobpilot.repository.JobRepository;
import org.springframework.stereotype.Service;

@Service
public class JobService {
    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }
    public JobDetailResponse create(JobRequest jobRequest) {
        Long min=jobRequest.getSalaryMin();
        Long max=jobRequest.getSalaryMax();
        if(min !=null && max!=null && min>max){
            throw new IllegalArgumentException("Minimum Salary cannot be  greater than maximum Salary");
        }
        Job saved =jobRepository.save(JobMapper.toEntity(jobRequest));
        return JobMapper.toDetail(saved);
    }
    public JobDetailResponse getById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new JobNotFoundException(id));
        return JobMapper.toDetail(job);
    }
}
