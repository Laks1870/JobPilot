package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.entities.Candidate;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.entities.SavedJob;
import com.example.jobpilot.exception.CandidateNotFoundException;
import com.example.jobpilot.exception.DuplicateSavedJobException;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.repository.CandidateRepository;
import com.example.jobpilot.repository.JobRepository;
import com.example.jobpilot.repository.SavedJobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)

public class SavedJobServiceTest {

    @Mock SavedJobRepository savedJobRepository;
    @Mock CandidateRepository candidateRepository;
    @Mock JobRepository jobRepository;
    @InjectMocks SavedJobService savedJobService;

    private Candidate candidate() {
        Candidate c = new Candidate();
        c.setId(1L);
        c.setName("Laks");
        c.setEmail("laks@test.com");
        return c;
    }

    private Job job() {
        Job j = new Job();
        j.setId(7L);
        j.setTitle("Backend Engineer");
        j.setCompany("Google");
        return j;
    }

    @Test
    void saveStoresAndReturnsJobSummary() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate()));
        when(jobRepository.findById(7L)).thenReturn(Optional.of(job()));
        when(savedJobRepository.existsByCandidateIdAndJobId(1L, 7L)).thenReturn(false);

        JobSummaryResponse res = savedJobService.save(1L, 7L);

        assertEquals(7L, (long) res.getId());
        assertEquals("Backend Engineer", res.getTitle());
        verify(savedJobRepository).save(any(SavedJob.class));
    }

    @Test
    void saveThrowsWhenAlreadySaved() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate()));
        when(jobRepository.findById(7L)).thenReturn(Optional.of(job()));
        when(savedJobRepository.existsByCandidateIdAndJobId(1L, 7L)).thenReturn(true);

        assertThrows(DuplicateSavedJobException.class, () -> savedJobService.save(1L, 7L));
        verify(savedJobRepository, never()).save(any());
    }

    @Test
    void saveThrowsWhenJobMissing() {
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate()));
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(JobNotFoundException.class, () -> savedJobService.save(1L, 99L));
        verify(savedJobRepository, never()).save(any());
    }

    @Test
    void listReturnsSavedJobsAsSummaries() {
        SavedJob sj = new SavedJob();
        sj.setCandidate(candidate());
        sj.setJob(job());

        when(candidateRepository.existsById(1L)).thenReturn(true);
        when(savedJobRepository.findByCandidateIdOrderBySavedAtDesc(1L)).thenReturn(List.of(sj));

        List<JobSummaryResponse> result = savedJobService.list(1L);

        assertEquals(1, result.size());
        assertEquals("Backend Engineer", result.get(0).getTitle());
    }

    @Test
    void listThrowsWhenCandidateMissing() {
        when(candidateRepository.existsById(99L)).thenReturn(false);

        assertThrows(CandidateNotFoundException.class, () -> savedJobService.list(99L));
    }

    @Test
    void removeThrowsWhenNotSaved() {
        when(savedJobRepository.findByCandidateIdAndJobId(1L, 7L)).thenReturn(Optional.empty());

        assertThrows(JobNotFoundException.class, () -> savedJobService.remove(1L, 7L));
        verify(savedJobRepository, never()).delete(any());
    }
}
