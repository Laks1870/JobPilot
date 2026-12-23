package com.example.jobpilot.service;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
public class EmbeddingServiceTest {
    private final EmbeddingModel model = mock(EmbeddingModel.class);
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final JobRepository jobRepository = mock(JobRepository.class);
    private final EmbeddingService service = new EmbeddingService(jdbc, jobRepository, model);
    @Test
    void toVectorLiteralFormatsValues() {
        assertEquals("[0.5,1.0]", EmbeddingService.toVectorLiteral(new float[]{0.5f, 1f}));
    }

    @Test
    void buildJobTextSkipsNullFields() {
        Job j = new Job();
        j.setTitle("Backend Engineer");
        j.setCompany("Google");

        String text = EmbeddingService.buildJobText(j);

        assertFalse(text.contains("null"));
        assertTrue(text.contains("Title: Backend Engineer"));
        assertTrue(text.contains("Company: Google"));
    }

    @Test
    void buildJobTextIncludesSkills() {
        Job j = new Job();
        j.setTitle("x");
        j.setSkills("Java, Spring");

        assertTrue(EmbeddingService.buildJobText(j).contains("Skills: Java, Spring"));
    }

    @Test
    void buildJobTextTruncatesLongDescription() {
        Job j = new Job();
        j.setTitle("x");
        j.setDescription("a".repeat(5000));

        String text = EmbeddingService.buildJobText(j);

        assertTrue(text.length() < 2100);
    }

    @Test
    void embedTextRejectsWrongDimensions() {
        when(model.embed(anyString())).thenReturn(new float[10]);

        assertThrows(IllegalStateException.class, () -> service.embedText("hi"));
    }

    @Test
    void embedTextReturnsVectorOfCorrectSize() {
        when(model.embed(anyString())).thenReturn(new float[768]);

        assertEquals(768, service.embedText("hi").length);
    }

    @Test
    void embedJobWritesVectorToDatabase() {
        when(model.embed(anyString())).thenReturn(new float[768]);
        Job j = new Job();
        j.setId(5L);
        j.setTitle("Backend Engineer");

        service.embedJob(j);

        verify(jdbc).update(anyString(), anyString(), anyLong());
    }
    @Test void embedBatchWritesAllVectors() {
        when(model.embed(anyList())).thenReturn(List.of(new float[768], new float[768]));
        Job a = new Job(); a.setId(1L); a.setTitle("a");
        Job b = new Job(); b.setId(2L); b.setTitle("b");
        assertEquals(2, service.embedBatch(List.of(a, b)));
        verify(jdbc).batchUpdate(anyString(), anyList());
    }

    @Test void embedBatchRejectsSizeMismatch() {
        when(model.embed(anyList())).thenReturn(List.of(new float[768]));
        Job a = new Job(); a.setId(1L); a.setTitle("a");
        Job b = new Job(); b.setId(2L); b.setTitle("b");
        assertThrows(IllegalStateException.class, () -> service.embedBatch(List.of(a, b)));
    }
}
