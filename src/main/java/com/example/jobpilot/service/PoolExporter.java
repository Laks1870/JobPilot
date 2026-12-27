package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.dto.SearchHit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
@Service
public class PoolExporter {
    static final int POOL_DEPTH=15;
    private final JobSearchService vectorSearch;
    private final KeywordSearchService keywordSearch;
    private final HybridSearchService hybridSearch;
    private final JdbcTemplate jdbcTemplate;

    public PoolExporter(JobSearchService vectorSearch,
                        KeywordSearchService keywordSearch,
                        HybridSearchService hybridSearch,
                        JdbcTemplate jdbcTemplate){
        this.vectorSearch=vectorSearch;
        this.keywordSearch=keywordSearch;
        this.hybridSearch=hybridSearch;
        this.jdbcTemplate=jdbcTemplate;
    }
    public int export(Path queriesFile, Path outFile) throws IOException {
        List<String> queries= Files.readAllLines(queriesFile).
                stream()
                .map(String::trim)
                .filter(s->!s.isEmpty())
                .toList();
        List<String> lines=new ArrayList<>();
        lines.add("query\texternal_id\ttitle\tcompany\tlocation\tseniority\tremote\tgrade");

        for(String query:queries){
            JobSearchRequest request=request(query);
            Map<Long, JobSummaryResponse> pool =new LinkedHashMap<>();
            for(List<SearchHit> hits:List.of(
                    vectorSearch.search(request),
                    keywordSearch.search(request),
                    hybridSearch.search(request)
            )){
                for(SearchHit hit:hits){
                    pool.putIfAbsent(hit.job().getId(), hit.job());
                }
            }
            pool.values().stream()
                    .sorted(Comparator.comparing(JobSummaryResponse::getId))
                    .forEach(job -> lines.add(row(query, externalId(job.getId()), job)));
        }
        Files.write(outFile, lines);          // UTF-8 by default
        return lines.size() - 1;
    }
    static JobSearchRequest request(String query) {
        JobSearchRequest r = new JobSearchRequest();
        r.setQueryText(query);
        r.setPage(0);
        r.setSize(POOL_DEPTH);
        return r;
    }
    private Long externalId(Long id) {
        return jdbcTemplate.queryForObject("SELECT external_id FROM jobs WHERE id = ?", Long.class, id);
    }

    static String row(String query, Long externalId, JobSummaryResponse job) {
        return String.join("\t",
                clean(query),
                String.valueOf(externalId),
                clean(job.getTitle()),
                clean(job.getCompany()),
                clean(job.getLocation()),
                clean(job.getSeniority()),
                String.valueOf(job.isRemote()),
                "");                          // empty grade column, for you to fill in
    }

    // tabs and newlines would break the file format
    static String clean(String s) {
        if (s == null) return "";
        return s.replaceAll("[\\t\\r\\n]+", " ").trim();
    }
}
