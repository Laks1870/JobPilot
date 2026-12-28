package com.example.jobpilot.controller;

import com.example.jobpilot.dto.CandidateRegisterRequest;
import com.example.jobpilot.dto.CandidateResponse;

import com.example.jobpilot.repository.CandidateRepository;
import com.example.jobpilot.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/candidates")
public class CandidateController {
    private CandidateService candidateService;
    public CandidateController(CandidateService candidateService){
        this.candidateService = candidateService;
    }
    @PostMapping
    public ResponseEntity<CandidateResponse> register(@Valid @RequestBody CandidateRegisterRequest request){
        CandidateResponse created=candidateService.register(request);
        return ResponseEntity.created(URI.create("/candidates/" + created.getId())).body(created);
    }
    @GetMapping("/{candidateId}")
    public CandidateResponse get(@PathVariable Long candidateId){
        return candidateService.getById(candidateId);
    }
}
