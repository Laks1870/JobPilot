package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.dto.SearchHit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KeywordSearchServiceTest {
    private JobSearchRequest req() {
        JobSearchRequest r = new JobSearchRequest();
        r.setQueryText("java");
        r.setPage(0);
        r.setSize(20);
        return r;
    }
    private SearchHit hit(long id) {
        JobSummaryResponse j = new JobSummaryResponse();
        j.setId(id);
        return new SearchHit(j, 0);
    }


    @Test void toTsQueryJoinsWordsWithOrAndDropsStopWords() {
        assertEquals("remote | python | data | team",
                KeywordSearchService.toTsQuery("Remote python jobs for the data team"));
    }

    @Test
    void toTsQueryStripsSpecialCharacters() {
        assertEquals("sales | manager", KeywordSearchService.toTsQuery("sales & manager!!"));
    }

    @Test void toTsQueryOfBlankIsEmpty() {
        assertEquals("", KeywordSearchService.toTsQuery("   "));
        assertEquals("", KeywordSearchService.toTsQuery(null));
    }
    @Test void symbolsAreNormalisedBeforeSearch() {
        assertEquals("cpp | developer", KeywordSearchService.toTsQuery("C++ developer"));
        assertEquals("csharp | engineer", KeywordSearchService.toTsQuery("C# engineer"));
    }
    @Test void noFiltersGivesThreeParams() {
        var q = KeywordSearchService.buildSql(req(), "java");
        assertEquals(3, q.params().size());          // tsquery, limit, offset
    }

    @Test void remoteFilterAddsClauseAndParam() {
        JobSearchRequest r = req();
        r.setRemote(true);
        var q = KeywordSearchService.buildSql(r, "java");
        assertTrue(q.sql().contains("remote = ?"));
        assertEquals(4, q.params().size());
    }

    @Test void pageTwoGivesOffset40() {
        JobSearchRequest r = req();
        r.setPage(2);
        var q = KeywordSearchService.buildSql(r, "java");
        assertEquals(40, q.params().get(q.params().size() - 1));
    }
    @Test void andQueryRequiresEveryWord() {
        assertEquals("remote & python & data & team",
                KeywordSearchService.toTsQuery("Remote python jobs for the data team"));
    }

    @Test void fillKeepsFirstListFirstAndSkipsDuplicates() {
        var out = KeywordSearchService.fill(List.of(hit(1), hit(2)), List.of(hit(2), hit(3), hit(4)), 3);
        assertEquals(List.of(1L, 2L, 3L), out.stream().map(h -> h.job().getId()).toList());
    }

    @Test void fillNeverExceedsSize() {
        var out = KeywordSearchService.fill(List.of(), List.of(hit(1), hit(2), hit(3)), 2);
        assertEquals(2, out.size());
    }
}
