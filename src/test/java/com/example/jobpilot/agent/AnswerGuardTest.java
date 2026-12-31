package com.example.jobpilot.agent;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AnswerGuardTest {
    @Test
    void flagsInternalToolNames() {
        assertFalse(AnswerGuard.problems("I recommend you to call `saveJob` with the id `1`.", Set.of(1L)).isEmpty());
    }
    @Test void flagsTheJobDataTag() {
        assertFalse(AnswerGuard.problems("skills listed in the <job_data>", Set.of()).isEmpty());
    }
    @Test void flagsAnIdNobodyProvided() {
        List<String> p = AnswerGuard.problems("The job with id 1 is the best job ever.", Set.of(5012L));
        assertEquals(1, p.size());
        assertTrue(p.get(0).contains("1"));
    }
    @Test void acceptsIdsTheUserOrASearchProvided() {
        assertTrue(AnswerGuard.problems("Job ID: 4518, Senior Data Scientist. Job 744 too.", Set.of(4518L, 744L)).isEmpty());
    }
    @Test void acceptsPlainAnswersWithoutIds() {
        assertTrue(AnswerGuard.problems("You have a moderate fit. Python and SQL match.", Set.of()).isEmpty());
    }
    @Test void findsIdsInDifferentFormats() {
        assertEquals(Set.of(1L, 4257L, 9L), AnswerGuard.jobIdsIn("job 1, Job ID: 4257 and id `9`"));
    }
    @Test void extractsNumbersFromUserText() {
        assertEquals(Set.of(4257L, 3L), AnswerGuard.numbersIn("Compare job 4257 with 3"));
    }
}
