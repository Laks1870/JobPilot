package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.entities.Candidate;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.entities.SavedJob;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.DuplicateSavedJobException;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.mapper.JobMapper;
import com.example.jobpilot.repository.CandidateRepository;
import com.example.jobpilot.repository.JobRepository;
import com.example.jobpilot.repository.SavedJobRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SavedJobService {
    private SavedJobRepository savedJobRepository;
    private CandidateRepository candidateRepository;
    private JobRepository jobRepository;
    public SavedJobService(SavedJobRepository savedJobRepository, CandidateRepository candidateRepository, JobRepository jobRepository) {
        this.savedJobRepository = savedJobRepository;
        this.candidateRepository = candidateRepository;
        this.jobRepository = jobRepository;
    }
    @Transactional
    public JobSummaryResponse save(Long candidateId, Long jobId) {
        Candidate candidate = candidateRepository.findById(candidateId).orElseThrow(()->new CandidateNotFoundException(candidateId));
        Job job = jobRepository.findById(jobId).orElseThrow(()->new JobNotFoundException(jobId));
        if(savedJobRepository.existsByCandidateIdAndJobId(candidateId, jobId)){
            throw new DuplicateSavedJobException(candidateId,jobId);
        }
        SavedJob saved=new SavedJob();
        saved.setJob(job);
        saved.setCandidate(candidate);
        savedJobRepository.save(saved);
        return JobMapper.toSummary(job);
    }

    @Transactional(readOnly=true)
    public List<JobSummaryResponse> list(Long candidateId){
        if(!candidateRepository.existsById(candidateId)){
            throw new CandidateNotFoundException(candidateId);
        }
        return savedJobRepository.findByCandidateIdOrderBySavedAtDesc(candidateId).stream()
                .map(sj -> JobMapper.toSummary(sj.getJob()))
                .toList();
    }

    @Transactional
    public void remove(Long candidateId, Long jobId) {
        SavedJob saved=savedJobRepository.findByCandidateIdAndJobId(candidateId,jobId)
                .orElseThrow(()->new JobNotFoundException(jobId));
        savedJobRepository.delete(saved);
    }
}
