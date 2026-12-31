package com.example.jobpilot.controller;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.ResumeProfile;
import com.example.jobpilot.dto.SearchHit;
import com.example.jobpilot.service.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

// TEMPORARY: for manual testing only. Delete this file before you commit.
@RestController
@RequestMapping ("/dev")
public class DevController {
    private final JobSkillService jobSkillService;
    private final ResumeProfileParser extractor;
    private final EmbeddingService embeddingService;
    private final JobSearchService vectorSearch;
    private final KeywordSearchService keywordSearch;
    private final HybridSearchService hybridSearch;
    private final PoolExporter poolExporter;
    private final EvalRunner evalRunner;
    public DevController(ResumeProfileParser extractor,
                         EmbeddingService embeddingService,
                         JobSearchService vectorSearch,
                         KeywordSearchService keywordSearch,
                         HybridSearchService hybridSearch,
                         PoolExporter poolExporter,
                         EvalRunner evalRunner,
                         JobSkillService jobSkillService) {
        this.extractor = extractor;
        this.embeddingService = embeddingService;
        this.vectorSearch = vectorSearch;
        this.keywordSearch = keywordSearch;
        this.hybridSearch = hybridSearch;
        this.poolExporter = poolExporter;
        this.evalRunner = evalRunner;
        this.jobSkillService = jobSkillService;
    }

    // resume text in, structured profile out
    @PostMapping("/extract")
    public ResumeProfile extract(@RequestBody String text) {
        return extractor.extract(text);
    }

    // embeds every active job that has no embedding yet
    @PostMapping("/embed-all")
    public EmbeddingService.EmbedResult embedAll() {
        return embeddingService.embedAll();
    }

    @PostMapping("/search-vector")
    public List<SearchHit> searchVector(@RequestBody JobSearchRequest request) {
        return vectorSearch.search(request);
    }

    @PostMapping("/search-keyword")
    public List<SearchHit> searchKeyword(@RequestBody JobSearchRequest request) {
        return keywordSearch.search(request);
    }

    @PostMapping("/eval")
    public String eval(@RequestParam(defaultValue = "tuning") String split) throws IOException {
        return evalRunner.run(Path.of("C:/Users/xlaks/Downloads/jobpilot/jobpilot/eval/pool_graded.tsv"), split);
    }

    @PostMapping("/search-hybrid")
    public List<SearchHit> searchHybrid(@RequestBody JobSearchRequest request) {
        return hybridSearch.search(request);
    }
    @PostMapping("/export-pool")
    public String exportPool() throws IOException {
        int rows = poolExporter.export(
                Path.of("C:/Users/xlaks/Downloads/jobpilot/jobpilot/eval/queries.txt"),
                Path.of("C:/Users/xlaks/Downloads/jobpilot/jobpilot/eval/pool.tsv"));
        return rows + " rows written";
    }
    @PostMapping("/backfill-skills")
    public Map<String, Integer> backfillSkills() {
        return Map.of("updated", jobSkillService.backfill());
    }
}