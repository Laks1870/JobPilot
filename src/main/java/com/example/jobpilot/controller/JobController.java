package com.example.jobpilot.controller;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobController {
    private final JobService jobService;
    public JobController(JobService jobService) {
        this.jobService = jobService;
    }
    @PostMapping
    public ResponseEntity<JobDetailResponse> create(@Valid @RequestBody JobRequest request){
        JobDetailResponse created =jobService.create(request);
        return ResponseEntity.created(URI.create("/jobs/"+created.getId())).body(created);
    }
    @GetMapping("/{id}")
    public JobDetailResponse get(@PathVariable Long id){
        return jobService.getById(id);
    }
    @GetMapping
    public List<JobSummaryResponse> list(@RequestParam(required = false) Boolean remote, @RequestParam(required = false) String location){
        return jobService.search(remote, location);
    }
}
