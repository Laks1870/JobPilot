package com.example.jobpilot.service;
import java.util.*;
import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.dto.SearchHit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class JobSearchService {
    record SqlQuery(String sql, List<Object> params) {}
    private final EmbeddingService embeddingService;
    private final JdbcTemplate jdbcTemplate;
    public JobSearchService(EmbeddingService embeddingService, JdbcTemplate jdbcTemplate) {
        this.embeddingService = embeddingService;
        this.jdbcTemplate = jdbcTemplate;
    }
    public List<SearchHit> search(JobSearchRequest request) {
        float[] q = embeddingService.embedText((request.getQueryText()));
        String vector=EmbeddingService.toVectorLiteral(q);
        SqlQuery query = buildSql(request,vector);
        return jdbcTemplate.query(query.sql(), (rs,i) -> {
            JobSummaryResponse job = new JobSummaryResponse();
            job.setId(rs.getLong("id"));
            job.setTitle(rs.getString("title"));
            job.setCompany(rs.getString("company"));
            job.setLocation(rs.getString("location"));
            job.setRemote(rs.getBoolean("remote"));
            job.setSeniority(rs.getString("seniority"));
            job.setSalaryMin(rs.getObject("salary_min", Long.class));
            job.setSalaryMax(rs.getObject("salary_max", Long.class));
            job.setPostedAt(rs.getTimestamp("posted_at").toInstant());
            return new SearchHit(job, rs.getDouble("score"));
        },query.params().toArray());
    }
    static SqlQuery buildSql(JobSearchRequest request, String vector) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, title, company, location, remote, seniority,
                       salary_min, salary_max, posted_at,
                       1 - (embedding <=> ?::vector) AS score
                FROM jobs
                WHERE active = true AND embedding IS NOT NULL
                """);
        List<Object> params=new ArrayList<>();
        params.add(vector);
        if (request.isRemote() !=null) {
            sql.append(" AND remote = ?\n");
            params.add(request.isRemote());
        }
        if (request.getLocation() != null && !request.getLocation().isBlank()) {
            sql.append(" AND lower(location) = lower(?)\n");
            params.add(request.getLocation().trim());
        }
        if (request.getSeniority() != null && !request.getSeniority().isBlank()) {
            sql.append(" AND lower(seniority) = lower(?)\n");
            params.add(request.getSeniority().trim());
        }
        sql.append(" ORDER BY embedding <=> ?::vector\n LIMIT ? OFFSET ?");
        params.add(vector);                       // for the ORDER BY
        params.add(request.getSize());
        params.add(request.getPage() * request.getSize());
        return new SqlQuery(sql.toString(), params);
    }
}
