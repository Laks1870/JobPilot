package com.example.jobpilot.service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RetrievalMetricsTest {

    @Test void recallCountsRelevantFoundOverAllRelevant() {
        Map<Long, Integer> g = Map.of(1L, 2, 3L, 1, 9L, 1);       // 3 relevant jobs
        assertEquals(2.0 / 3, RetrievalMetrics.recallAtK(List.of(1L, 2L, 3L), g, 3), 1e-9);
        assertEquals(1.0 / 3, RetrievalMetrics.recallAtK(List.of(1L, 2L, 3L), g, 1), 1e-9);
    }

    @Test void recallIsZeroWhenNothingIsRelevant() {
        assertEquals(0, RetrievalMetrics.recallAtK(List.of(1L), Map.of(1L, 0), 5));
    }

    @Test void precisionCountsRelevantInTopK() {
        assertEquals(0.5, RetrievalMetrics.precisionAtK(List.of(1L, 2L, 3L), Map.of(1L, 1), 2), 1e-9);
    }

    @Test void reciprocalRankIsOneOverFirstRelevantPosition() {
        assertEquals(1.0 / 3, RetrievalMetrics.reciprocalRank(List.of(5L, 6L, 7L), Map.of(7L, 1)), 1e-9);
        assertEquals(0, RetrievalMetrics.reciprocalRank(List.of(5L), Map.of(7L, 1)));
    }

    @Test
    void ndcgIsOneForPerfectOrder() {
        Map<Long, Integer> g = Map.of(1L, 2, 2L, 1);
        assertEquals(1.0, RetrievalMetrics.ndcgAtK(List.of(1L, 2L), g, 10), 1e-9);
    }

    @Test void ndcgDropsWhenOrderIsWorse() {
        Map<Long, Integer> g = Map.of(1L, 2, 2L, 1);
        double swapped = RetrievalMetrics.ndcgAtK(List.of(2L, 1L), g, 10);
        assertTrue(swapped > 0 && swapped < 1.0);
    }

    @Test void ndcgIsZeroWithoutRelevantJobs() {
        assertEquals(0, RetrievalMetrics.ndcgAtK(List.of(1L), Map.of(1L, 0), 10));
    }
}