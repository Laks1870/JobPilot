package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.mapper.JobMapper;
import com.example.jobpilot.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public List<JobSummaryResponse> search(Boolean remote, String location) {
        boolean hasLocation = location != null && !location.isBlank();

        List<Job> jobs;
        if (remote != null && hasLocation) {
            jobs = jobRepository.findByRemoteAndLocationIgnoreCaseAndActiveTrue(remote, location.trim());
        } else if (remote != null) {
            jobs = jobRepository.findByRemoteAndActiveTrue(remote);
        } else if (hasLocation) {
            jobs = jobRepository.findByLocationIgnoreCaseAndActiveTrue(location.trim());
        } else {
            jobs = jobRepository.findByActiveTrue();
        }

        return jobs.stream().map(JobMapper::toSummary).toList();
    }
}
