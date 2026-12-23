package com.example.jobpilot.controller;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.ResumeProfile;
import com.example.jobpilot.dto.SearchHit;
import com.example.jobpilot.service.EmbeddingService;
import com.example.jobpilot.service.JobSearchService;
import com.example.jobpilot.service.ResumeProfileParser;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// TEMPORARY: for manual testing only. Delete before committing.
@RestController
@RequestMapping("/dev")
public class DevController {

    private final ResumeProfileParser extractor;
    private final EmbeddingService embeddingService;
    private final JobSearchService jobSearchService;

    public DevController(ResumeProfileParser extractor,
                         EmbeddingService embeddingService,
                         JobSearchService jobSearchService) {
        this.extractor = extractor;
        this.embeddingService = embeddingService;
        this.jobSearchService = jobSearchService;
    }

    @PostMapping("/extract")
    public ResumeProfile extract(@RequestBody String text) {
        return extractor.extract(text);
    }

    @PostMapping("/embed-all")
    public EmbeddingService.EmbedResult embedAll() {
        return embeddingService.embedAll();
    }

    @PostMapping("/search")
    public List<SearchHit> search(@RequestBody JobSearchRequest request) {
        return jobSearchService.search(request);
    }
}