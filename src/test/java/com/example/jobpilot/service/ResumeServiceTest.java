package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.entities.Candidate;
import com.example.jobpilot.entities.Resume;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.exception.ResumeParseException;
import com.example.jobpilot.repository.CandidateRepository;
import com.example.jobpilot.repository.ResumeRepository;
import com.example.jobpilot.util.TextExtractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ResumeServiceTest {

    @Mock ResumeRepository resumeRepository;
    @Mock CandidateRepository candidateRepository;
    @Mock TextExtractor textExtractor;
    @InjectMocks ResumeService resumeService;

    private InputStream dummyStream() {
        return new ByteArrayInputStream(new byte[0]);
    }

    private Candidate candidate() {
        Candidate c = new Candidate();
        c.setId(1L);
        c.setName("Laks");
        c.setEmail("laks@test.com");
        return c;
    }

    @Test
    void uploadSavesResumeLinkedToCandidate() throws Exception {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate()));
        when(textExtractor.extract(any(InputStream.class))).thenReturn("some text");
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> {
            Resume r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        ResumeResponse res = resumeService.upload(1L, "cv.pdf", dummyStream());

        assertEquals(10L, res.getId());
        assertEquals("cv.pdf", res.getFileName());
    }

    @Test
    void uploadThrowsWhenCandidateMissing() throws Exception {
        when(candidateRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CandidateNotFoundException.class,
                () -> resumeService.upload(99L, "cv.pdf", dummyStream()));
        verify(resumeRepository, never()).save(any());
    }

    @Test
    void uploadThrowsWhenTextIsBlank() throws Exception {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate()));
        when(textExtractor.extract(any(InputStream.class))).thenReturn("   ");

        assertThrows(ResumeParseException.class,
                () -> resumeService.upload(1L, "cv.pdf", dummyStream()));
        verify(resumeRepository, never()).save(any());
    }

    @Test
    void uploadDeactivatesPreviousResumes() throws Exception {
        Resume old = new Resume();
        old.setActive(true);

        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate()));
        when(textExtractor.extract(any(InputStream.class))).thenReturn("new text");
        when(resumeRepository.findByCandidateIdAndActiveTrue(1L)).thenReturn(List.of(old));
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));

        resumeService.upload(1L, "cv2.pdf", dummyStream());

        assertFalse(old.isActive());
    }
    @Test
    void getLatestReturnsActiveResume() {
        Resume r = new Resume();
        r.setId(5L);
        r.setFileName("cv.pdf");
        when(resumeRepository.findByCandidateIdAndActiveTrue(1L)).thenReturn(List.of(r));

        ResumeResponse res = resumeService.getLatest(1L);

        assertEquals(5L, res.getId());
    }

    @Test
    void getLatestThrowsWhenNoResume() {
        when(resumeRepository.findByCandidateIdAndActiveTrue(1L)).thenReturn(List.of());

        assertThrows(ResumeNotFoundException.class, () -> resumeService.getLatest(1L));
    }
}