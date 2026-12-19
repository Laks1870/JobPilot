package com.example.jobpilot.mapper;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.entities.Job;

public class JobMapper {

    public static Job toEntity(JobRequest r){
        Job job = new Job();
        job.setTitle(r.getTitle());
        job.setCompany(r.getCompany());
        job.setDescription(r.getDescription());
        job.setLocation(r.getLocation());
        job.setRemote(r.isRemote());
        job.setSeniority(r.getSeniority());
        job.setSkills(r.getSkills());
        job.setSalaryMin(r.getSalaryMin());
        job.setSalaryMax(r.getSalaryMax());
        return job;
    }
    public static JobSummaryResponse toSummary(Job job) {
        JobSummaryResponse response = new JobSummaryResponse();
        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setCompany(job.getCompany());
        response.setLocation(job.getLocation());
        response.setRemote(job.isRemote());
        response.setSeniority(job.getSeniority());
        response.setSalaryMin(job.getSalaryMin());
        response.setSalaryMax(job.getSalaryMax());
        response.setPostedAt(job.getPostedAt());
        return response;
    }
        public static JobDetailResponse toDetail(Job job){
            JobDetailResponse jobResponse = new JobDetailResponse();
            jobResponse.setId(job.getId());
            jobResponse.setTitle(job.getTitle());
            jobResponse.setCompany(job.getCompany());
            jobResponse.setLocation(job.getLocation());
            jobResponse.setRemote(job.isRemote());
            jobResponse.setSeniority(job.getSeniority());
            jobResponse.setSalaryMin(job.getSalaryMin());
            jobResponse.setSalaryMax(job.getSalaryMax());
            jobResponse.setDescription(job.getDescription());
            jobResponse.setSkills(job.getSkills());
            jobResponse.setPostedAt(job.getPostedAt());
            return jobResponse;
    }
}
