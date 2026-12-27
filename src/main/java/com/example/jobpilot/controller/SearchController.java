package com.example.jobpilot.controller;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.SearchHit;
import com.example.jobpilot.service.HybridSearchService;
import com.example.jobpilot.service.JobSearchService;
import com.example.jobpilot.service.KeywordSearchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/search")
public class SearchController {
    private final JobSearchService vectorSearch;
    private final KeywordSearchService  keywordSearch;
    private final HybridSearchService hybridSearch;

    public SearchController(JobSearchService vectorSearch, KeywordSearchService keywordSearch, HybridSearchService hybridSearch) {
        this.vectorSearch = vectorSearch;
        this.keywordSearch = keywordSearch;
        this.hybridSearch = hybridSearch;
    }
    @GetMapping
    public List<SearchHit> search(@Valid JobSearchRequest request,
                                  @RequestParam(defaultValue = "vector") String mode){
        return switch (mode){
            case "vector" -> vectorSearch.search(request);
            case "keyword" -> keywordSearch.search(request);
            case "hybrid" -> hybridSearch.search(request);
            default -> throw new IllegalArgumentException("mode must be vector, keyword or hybrid");
        };
    }
}
