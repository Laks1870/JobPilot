package com.example.jobpilot.mapper;

import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.dto.SearchHit;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SearchHitRowMapper implements RowMapper<SearchHit> {

    @Override
    public SearchHit mapRow(ResultSet rs, int rowNum) throws SQLException {
        JobSummaryResponse job = new JobSummaryResponse();
        job.setId(rs.getLong("id"));
        job.setTitle(rs.getString("title"));
        job.setCompany(rs.getString("company"));
        job.setLocation(rs.getString("location"));
        job.setRemote(rs.getBoolean("remote"));
        job.setSeniority(rs.getString("seniority"));
        job.setSalaryMin(rs.getObject("salary_min", Long.class));   // null stays null
        job.setSalaryMax(rs.getObject("salary_max", Long.class));
        job.setPostedAt(rs.getTimestamp("posted_at").toInstant());
        return new SearchHit(job, rs.getDouble("score"));
    }
}
