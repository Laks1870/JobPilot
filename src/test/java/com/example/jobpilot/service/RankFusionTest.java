package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.dto.SearchHit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RankFusionTest {

    private SearchHit hit(long id) {
        JobSummaryResponse j = new JobSummaryResponse();
        j.setId(id);
        return new SearchHit(j, 0);
    }

    private List<Long> ids(List<SearchHit> hits) {
        return hits.stream().map(h -> h.job().getId()).toList();
    }

    @Test
    void jobInBothListsBeatsJobInOne() {
        // job 1 is first in list A only; job 2 is second in A and first in B
        var fused = RankFusion.fuse(List.of(List.of(hit(1), hit(2)), List.of(hit(2))), 60, 10);
        assertEquals(List.of(2L, 1L), ids(fused));
    }

    @Test void jobInOnlyOneListStillAppears() {
        var fused = RankFusion.fuse(List.of(List.of(hit(1)), List.of(hit(2))), 60, 10);
        assertEquals(List.of(1L, 2L), ids(fused));   // equal scores, so lower id first
    }

    @Test void sameInputGivesSameOutput() {
        var input = List.of(List.of(hit(3), hit(1), hit(2)), List.of(hit(2), hit(3)));
        assertEquals(ids(RankFusion.fuse(input, 60, 10)), ids(RankFusion.fuse(input, 60, 10)));
    }

    @Test void topNTruncates() {
        var fused = RankFusion.fuse(List.of(List.of(hit(1), hit(2), hit(3))), 60, 2);
        assertEquals(2, fused.size());
    }
    @Test void higherWeightedListWinsAtEqualRank() {
        // job 1 is first in the vector list (weight 2), job 2 is first in the keyword list (weight 1)
        var fused = RankFusion.fuse(List.of(List.of(hit(1)), List.of(hit(2))), List.of(2.0, 1.0), 60, 10);
        assertEquals(List.of(1L, 2L), ids(fused));
    }

    @Test void equalWeightsGiveSameResultAsUnweighted() {
        var input = List.of(List.of(hit(3), hit(1)), List.of(hit(1), hit(2)));
        assertEquals(ids(RankFusion.fuse(input, 60, 10)),
                ids(RankFusion.fuse(input, List.of(1.0, 1.0), 60, 10)));
    }
}