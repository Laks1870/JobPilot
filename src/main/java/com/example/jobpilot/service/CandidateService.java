package com.example.jobpilot.service;

import com.example.jobpilot.dto.CandidateRegisterRequest;
import com.example.jobpilot.dto.CandidateResponse;
import com.example.jobpilot.entities.Candidate;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.DuplicateEmailException;
import com.example.jobpilot.repository.CandidateRepository;
import com.example.jobpilot.repository.JobRepository;
import org.springframework.stereotype.Service;

@Service
public class CandidateService {
    private CandidateRepository candidateRepository;
    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }
    public CandidateResponse register(CandidateRegisterRequest candidateRegisterRequest) {

        if(candidateRepository.existsByEmail(candidateRegisterRequest.getEmail())){
            throw new DuplicateEmailException(candidateRegisterRequest.getEmail());
        }
        Candidate candidate = new Candidate();
        candidate.setName(candidateRegisterRequest.getName());
        candidate.setEmail(candidateRegisterRequest.getEmail());
        ;
        Candidate saved =candidateRepository.save(candidate);
        return toResponse(saved);
    }
    public CandidateResponse getById(Long id) {
        Candidate c = candidateRepository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));
        return toResponse(c);
    }
    private CandidateResponse toResponse(Candidate candidate) {
        CandidateResponse candidateResponse = new CandidateResponse();
        candidateResponse.setId(candidate.getId());
        candidateResponse.setName(candidate.getName());
        candidateResponse.setEmail(candidate.getEmail());
        candidateResponse.setCreatedAt(candidateResponse.getCreatedAt());
        return candidateResponse;
    }
}
