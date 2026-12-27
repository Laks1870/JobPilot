package com.example.jobpilot.service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.example.jobpilot.service.EvalRunner.MIN_RELEVANT;
import static org.junit.jupiter.api.Assertions.*;

public class EvalRunnerTest {
    private static final String HEADER = "query\texternal_id\ttitle\tcompany\tlocation\tseniority\tremote\tgrade";

    @Test void parseGradesGroupsByQuery() {
        var g = EvalRunner.parseGrades(List.of(HEADER,
                "q1\t100\tt\tc\tl\ts\tfalse\t2",
                "q1\t101\tt\tc\tl\ts\tfalse\t0",
                "q2\t100\tt\tc\tl\ts\tfalse\t1"));
        assertEquals(2, g.size());
        assertEquals(2, g.get("q1").get(100L));
        assertEquals(1, g.get("q2").get(100L));
    }

    @Test void parseGradesRejectsBlankGrade() {
        assertThrows(IllegalArgumentException.class, () -> EvalRunner.parseGrades(List.of(HEADER,
                "q1\t100\tt\tc\tl\ts\tfalse\t")));
    }

    @Test void parseGradesRejectsGradeOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> EvalRunner.parseGrades(List.of(HEADER,
                "q1\t100\tt\tc\tl\ts\tfalse\t5")));
    }
    static boolean eligible(Map<Long, Integer> grades) {
        return grades.values().stream().filter(g -> g >= 1).count() >= MIN_RELEVANT;
    }
    @Test void queryWithTwoRelevantJobsIsSkipped() {
            assertFalse(EvalRunner.eligible(Map.of(1L, 2, 2L, 1, 3L, 0)));
        }
    @Test void queryWithThreeRelevantJobsIsKept() {
            assertTrue(EvalRunner.eligible(Map.of(1L, 2, 2L, 1, 3L, 1)));
        }
    @Test void parseGradesStripsQuotesFromQuery() {
        var g = EvalRunner.parseGrades(List.of(HEADER, "\"C++ developer\"\t100\tt\tc\tl\ts\tfalse\t1"));
        assertTrue(g.containsKey("C++ developer"));
    }

    @Test void percentileUsesNearestRank() {
        List<Double> v = new ArrayList<>();
        for (int i = 1; i <= 20; i++) v.add((double) i);
        assertEquals(19.0, EvalRunner.percentile(v, 95));
        assertEquals(10.0, EvalRunner.percentile(v, 50));
    }

    @Test
    void meanOfEmptyIsZero() {
        assertEquals(0.0, EvalRunner.mean(List.of()));
    }

    @Test void tuningAndHeldOutSplitAreDisjointAndCoverEverything() {
        for (String q : List.of("accountant", "truck driver", "SAP consultant", "CDL class A")) {
            assertNotEquals(EvalRunner.inSplit(q, "tuning"), EvalRunner.inSplit(q, "heldout"));
            assertTrue(EvalRunner.inSplit(q, "all"));
        }
    }

    @Test void heldOutHasExactlySixQueries() {
        assertEquals(6, EvalRunner.HELD_OUT.size());
    }

    @Test void unknownSplitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> EvalRunner.inSplit("x", "bogus"));
    }
}
