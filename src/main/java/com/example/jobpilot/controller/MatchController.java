package com.example.jobpilot.controller;

import com.example.jobpilot.dto.MatchResponse;
import com.example.jobpilot.service.MatchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/candidates/{candidateId}/match")
public class MatchController {
    private final MatchService matchService;
    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }
    @GetMapping("/{jobId}")
    public MatchResponse match(@PathVariable Long candidateId,
                               @PathVariable Long jobId){
        return matchService.match(candidateId, jobId);
    }
}
