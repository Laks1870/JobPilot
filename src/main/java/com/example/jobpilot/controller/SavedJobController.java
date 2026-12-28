package com.example.jobpilot.controller;

import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.service.SavedJobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/candidates/{candidateId}/saved-jobs")
public class SavedJobController {
    private final SavedJobService savedJobService;
    public SavedJobController(SavedJobService savedJobService) {
        this.savedJobService = savedJobService;
    }
    @PostMapping("/{jobId}")
    public ResponseEntity<JobSummaryResponse> save(@PathVariable Long candidateId,
                                                   @PathVariable Long jobId){
        return ResponseEntity.status(HttpStatus.CREATED).body(savedJobService.save(candidateId, jobId));
    }
    @GetMapping
    public List<JobSummaryResponse> list(@PathVariable Long candidateId){
        return savedJobService.list(candidateId);
    }
    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> remove(@PathVariable Long candidateId, @PathVariable Long jobId){
        savedJobService.remove(candidateId, jobId);
        return ResponseEntity.noContent().build();
    }
}
