package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.dto.SearchHit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HybridSearchServiceTest {
    private SearchHit hit(long id) {
        JobSummaryResponse j = new JobSummaryResponse();
        j.setId(id);
        return new SearchHit(j, 0);
    }

    @Test
    void sliceReturnsRequestedPage() {
        var hits = List.of(hit(1), hit(2), hit(3), hit(4), hit(5));
        assertEquals(2, HybridSearchService.slice(hits, 1, 2).size());
        assertEquals(3L, HybridSearchService.slice(hits, 1, 2).get(0).job().getId());
    }

    @Test void slicePastTheEndIsEmpty() {
        assertTrue(HybridSearchService.slice(List.of(hit(1)), 5, 10).isEmpty());
    }

    @Test void candidateRequestKeepsFiltersButResetsPaging() {
        JobSearchRequest r = new JobSearchRequest();
        r.setQueryText("java");
        r.setRemote(true);
        r.setPage(3);
        r.setSize(10);
        JobSearchRequest c = HybridSearchService.candidateRequest(r);
        assertEquals(true, c.isRemote());
        assertEquals(0, c.getPage());
        assertEquals(50, c.getSize());
    }
    @Test void candidateRequestKeepsNullRemoteAsNull() {
        JobSearchRequest r = new JobSearchRequest();
        r.setQueryText("java");
        assertNull(HybridSearchService.candidateRequest(r).isRemote());
    }
}
