package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSummaryResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PoolExporterTest {

    @Test
    void cleanReplacesTabsAndNewlines() {
        assertEquals("a b c", PoolExporter.clean("a\tb\nc"));
    }

    @Test void cleanOfNullIsEmpty() {
        assertEquals("", PoolExporter.clean(null));
    }

    @Test void rowHasEightColumnsAndEmptyGrade() {
        JobSummaryResponse j = new JobSummaryResponse();
        j.setTitle("Data Scientist");
        j.setCompany("Acme");
        String[] cols = PoolExporter.row("python data scientist", 123L, j).split("\t", -1);
        assertEquals(8, cols.length);
        assertEquals("123", cols[1]);
        assertEquals("", cols[7]);
    }
}
