package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JobServiceTest {
    @Mock
    JobRepository  jobRepository;
    @InjectMocks
    JobService jobService;

    @Test
    public void createSavesAndReturnsDetail(){
        JobRequest jobRequest = new JobRequest();
        jobRequest.setTitle("Backend Engineer");
        jobRequest.setCompany("Google");
        jobRequest.setSkills("Java, Spring");

        when(jobRepository.save(any(Job.class))).thenAnswer(inv-> {
           Job j =inv.getArgument(0);
           j.setId(1L);
           return j;
        });
        JobDetailResponse jobDetailResponse = jobService.create(jobRequest);
        assertEquals(1L, jobDetailResponse.getId());
        assertEquals("Java, Spring", jobDetailResponse.getSkills());
    }
    @Test
    void createRejectsInvertedSalaryRange() {
        JobRequest req = new JobRequest();
        req.setTitle("x"); req.setCompany("y");
        req.setSalaryMin(5000L); req.setSalaryMax(1000L);

        assertThrows(IllegalArgumentException.class, () -> jobService.create(req));
        verify(jobRepository, never()).save(any());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(JobNotFoundException.class, () -> jobService.getById(99L));
    }
    @Test
    void searchWithNoFiltersReturnsAllActive() {
        Job job = new Job();
        job.setId(1L);
        job.setTitle("Backend Engineer");
        job.setCompany("Google");
        when(jobRepository.findByActiveTrue()).thenReturn(List.of(job));

        List<JobSummaryResponse> result = jobService.search(null, null);

        assertEquals(1, result.size());
        assertEquals("Backend Engineer", result.get(0).getTitle());
    }

    @Test
    void searchWithRemoteAndLocationUsesCombinedQuery() {
        when(jobRepository.findByRemoteAndLocationIgnoreCaseAndActiveTrue(true, "Delhi"))
                .thenReturn(List.of());

        jobService.search(true, " Delhi ");

        verify(jobRepository).findByRemoteAndLocationIgnoreCaseAndActiveTrue(true, "Delhi");
        verify(jobRepository, never()).findByActiveTrue();
    }
}
