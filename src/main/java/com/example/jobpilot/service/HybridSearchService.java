package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.SearchHit;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HybridSearchService {
    static final int CANDIDATES=50;
    static final int RRF_K=60;

    private final JobSearchService vectorSearch;
    private final KeywordSearchService keywordSearch;
    public HybridSearchService(JobSearchService vectorSearch, KeywordSearchService keywordSearch) {
        this.vectorSearch = vectorSearch;
        this.keywordSearch = keywordSearch;
    }
    static JobSearchRequest candidateRequest(JobSearchRequest r) {
        JobSearchRequest c = new JobSearchRequest();
        c.setQueryText(r.getQueryText());
        c.setRemote(r.isRemote());
        c.setLocation(r.getLocation());
        c.setSeniority(r.getSeniority());
        c.setPage(0);
        c.setSize(CANDIDATES);
        return c;
    }
    static List<SearchHit> slice(List<SearchHit> hits, int page, int size) {
        int from = page * size;
        if (from >= hits.size()) {
            return List.of();
        }
        return List.copyOf(hits.subList(from, Math.min(from + size, hits.size())));
    }
    public List<SearchHit> search(JobSearchRequest request) {
        return search(request, 1.0, RRF_K);
    }

    public List<SearchHit> search(JobSearchRequest request, double vectorWeight, int k) {
        JobSearchRequest candidates = candidateRequest(request);
        List<SearchHit> byVector = vectorSearch.search(candidates);
        List<SearchHit> byKeyword = keywordSearch.search(candidates);
        List<SearchHit> fused = RankFusion.fuse(
                List.of(byVector, byKeyword), List.of(vectorWeight, 1.0), k, CANDIDATES * 2);
        return slice(fused, request.getPage(), request.getSize());
    }
}
