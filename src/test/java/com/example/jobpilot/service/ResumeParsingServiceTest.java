package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeProfile;
import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.entities.Resume;
import com.example.jobpilot.exception.ResumeParseException;
import com.example.jobpilot.repository.ResumeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResumeParsingServiceTest {
    @Mock
    ResumeRepository resumeRepository;
    @Mock
    ResumeProfileParser extractor;
    @InjectMocks
    ResumeParsingService service;

    private Resume resume() {
        Resume r = new Resume();
        r.setId(1L);
        r.setRawText("Java developer, Spring Boot, SQL");
        return r;
    }

    private ResumeProfile valid() {
        return new ResumeProfile("Laks", List.of("Java", "SQL"), 8.5, 1, "B.Tech", List.of("JobPilot"));
    }

    @Test
    void validProfileOnFirstTryIsSaved() {
        when(resumeRepository.findById(1L)).thenReturn(Optional.of(resume()));
        when(extractor.extract(any())).thenReturn(valid());
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));

        ResumeResponse res = service.parse(1L);

        assertEquals("Java, SQL", res.getSkills());
        verify(extractor, times(1)).extract(any());
    }

    @Test
    void retriesAfterExtractorFailure() {
        when(resumeRepository.findById(1L)).thenReturn(Optional.of(resume()));
        when(extractor.extract(any()))
                .thenThrow(new RuntimeException("bad json"))
                .thenReturn(valid());
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));

        service.parse(1L);

        verify(extractor, times(2)).extract(any());
    }

    @Test
    void threeInvalidResultsThrowAndNeverSave() {
        ResumeProfile bad = new ResumeProfile("x", List.of(), null, null, null, null);
        when(resumeRepository.findById(1L)).thenReturn(Optional.of(resume()));
        when(extractor.extract(any())).thenReturn(bad);

        assertThrows(ResumeParseException.class, () -> service.parse(1L));
        verify(extractor, times(3)).extract(any());
        verify(resumeRepository, never()).save(any());
    }

    @Test
    void isValidRejectsBadCgpaAndEmptySkills() {
        assertFalse(ResumeParsingService.isValid(
                new ResumeProfile("x", List.of("Java"), 15.0, 1, null, null)));
        assertFalse(ResumeParsingService.isValid(
                new ResumeProfile("x", List.of(), 8.0, 1, null, null)));
        assertTrue(ResumeParsingService.isValid(valid()));
    }
}
