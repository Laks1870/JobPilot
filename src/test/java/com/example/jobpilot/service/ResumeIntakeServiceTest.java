package com.example.jobpilot.service;

import com.example.jobpilot.dto.ResumeResponse;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.ResumeParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeIntakeServiceTest {

    @Mock
    ResumeService resumeService;
    @Mock ResumeParsingService parsingService;
    @InjectMocks
    ResumeIntakeService intake;

    private ResumeResponse response(Long id, String skills) {
        ResumeResponse r = new ResumeResponse();
        r.setId(id);
        r.setSkills(skills);
        return r;
    }

    @Test
    void returnsParsedResumeWhenParsingWorks() {
        when(resumeService.upload(eq(1L), eq("cv.pdf"), any())).thenReturn(response(7L, null));
        when(parsingService.parse(7L)).thenReturn(response(7L, "Java, SQL"));

        assertEquals("Java, SQL", intake.uploadAndParse(1L, "cv.pdf", InputStream.nullInputStream()).getSkills());
    }

    @Test void keepsUploadWhenParsingFails() {
        when(resumeService.upload(eq(1L), eq("cv.pdf"), any())).thenReturn(response(7L, null));
        when(parsingService.parse(7L)).thenThrow(new ResumeParseException("bad json"));

        ResumeResponse res = intake.uploadAndParse(1L, "cv.pdf", InputStream.nullInputStream());

        assertEquals(7L, (long) res.getId());
        assertNull(res.getSkills());
    }

    @Test void doesNotParseWhenUploadFails() {
        when(resumeService.upload(eq(1L), eq("cv.pdf"), any())).thenThrow(new CandidateNotFoundException(1L));

        assertThrows(CandidateNotFoundException.class,
                () -> intake.uploadAndParse(1L, "cv.pdf", InputStream.nullInputStream()));
        verify(parsingService, never()).parse(any());
    }
}