package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSearchRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JobSearchServiceTest {
    private JobSearchRequest req() {
        JobSearchRequest r = new JobSearchRequest();
        r.setQueryText("java");
        r.setPage(0);
        r.setSize(20);
        return r;
    }

    @Test
    void noFiltersAddsNoExtraClauses() {
        var q = JobSearchService.buildSql(req(), "[1]");
        assertFalse(q.sql().contains("lower(location)"));
        assertFalse(q.sql().contains("remote = ?"));
        assertEquals(4, q.params().size());   // vector, vector, limit, offset
    }

    @Test void remoteFilterAddsClauseAndParam() {
        JobSearchRequest r = req();
        r.setRemote(true);
        var q = JobSearchService.buildSql(r, "[1]");
        assertTrue(q.sql().contains("remote = ?"));
        assertEquals(5, q.params().size());
        assertEquals(true, q.params().get(1));
    }

    @Test void pageTwoGivesOffset40() {
        JobSearchRequest r = req();
        r.setPage(2);
        var q = JobSearchService.buildSql(r, "[1]");
        assertEquals(40, q.params().get(q.params().size() - 1));
    }
}
