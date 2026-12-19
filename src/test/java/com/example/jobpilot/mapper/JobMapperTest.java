package com.example.jobpilot.mapper;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.entities.Job;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JobMapperTest {

    private static final Instant POSTED = Instant.parse("2026-12-01T10:00:00Z");

    private Job sampleJob() {
        Job job = new Job();
        job.setId(1L);
        job.setTitle("Backend Engineer");
        job.setCompany("Google");
        job.setLocation("London");
        job.setRemote(true);
        job.setSeniority("fresher");
        job.setSkills("Node.js, express.js, react.js");
        job.setDescription("Backend Engineer with Java");
        job.setSalaryMin(2000000L);
        job.setSalaryMax(5000000L);
        job.setPostedAt(POSTED);
        return job;
    }

    @Test
    void toDetailCopiesEveryField() {
        JobDetailResponse res = JobMapper.toDetail(sampleJob());

        assertEquals(1L, res.getId());
        assertEquals("Backend Engineer", res.getTitle());
        assertEquals("Google", res.getCompany());
        assertEquals("London", res.getLocation());
        assertEquals(true, res.isRemote());
        assertEquals("fresher", res.getSeniority());
        assertEquals("Node.js, express.js, react.js", res.getSkills());
        assertEquals("Backend Engineer with Java", res.getDescription());
        assertEquals(2000000L, res.getSalaryMin());
        assertEquals(5000000L, res.getSalaryMax());
        assertEquals(POSTED, res.getPostedAt());
    }

    @Test
    void toSummaryCopiesEveryField() {
        JobSummaryResponse res = JobMapper.toSummary(sampleJob());

        assertEquals(1L, res.getId());
        assertEquals("Backend Engineer", res.getTitle());
        assertEquals("Google", res.getCompany());
        assertEquals("London", res.getLocation());
        assertEquals(true, res.isRemote());
        assertEquals("fresher", res.getSeniority());
        assertEquals(2000000L, res.getSalaryMin());
        assertEquals(5000000L, res.getSalaryMax());
        assertEquals(POSTED, res.getPostedAt());
    }

    @Test
    void toEntityDoesNotSetId() {
        JobRequest req = new JobRequest();
        req.setTitle("Backend Engineer");
        req.setCompany("Google");
        req.setLocation("London");
        req.setRemote(true);
        req.setSeniority("fresher");
        req.setSkills("Node.js, express.js, react.js");
        req.setDescription("Backend Engineer with Java");
        req.setSalaryMin(2000000L);
        req.setSalaryMax(5000000L);

        Job job = JobMapper.toEntity(req);
        assertNull(job.getId());
        assertEquals("Backend Engineer", job.getTitle());
        assertEquals("Google", job.getCompany());
        assertEquals("London", job.getLocation());
        assertEquals(true, job.isRemote());
        assertEquals("fresher", job.getSeniority());
        assertEquals(2000000L, job.getSalaryMin());
        assertEquals(5000000L, job.getSalaryMax());
    }
}