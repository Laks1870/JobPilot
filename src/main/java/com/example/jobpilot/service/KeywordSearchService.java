package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.SearchHit;
import com.example.jobpilot.mapper.SearchHitRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class KeywordSearchService {
    record SqlQuery(String sql, List<Object> params){}
    private static final Set<String> STOP_WORDS= Set.of("a", "an", "and", "the", "for", "in", "of", "to", "with", "or", "at", "on",
            "is", "are", "me", "near", "job", "jobs");
    private final JdbcTemplate jdbcTemplate;

    public KeywordSearchService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    static String toTsQuery(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.toLowerCase()
                .replace("c++", "cpp")
                .replace("c#", "csharp")
                .replace(".net", "dotnet");

        Set<String> words = new LinkedHashSet<>();
        for (String w : normalized.split("[^a-z0-9]+")) {
            if (w.length() >= 2 && !STOP_WORDS.contains(w)) {
                words.add(w);
            }
        }
        return String.join(" | ", tokens(text));
    }
    static List<String> tokens(String text) {
        if (text == null) return List.of();
        String normalized = text.toLowerCase()
                .replace("c++", "cpp").replace("c#", "csharp").replace(".net", "dotnet");
        Set<String> words = new LinkedHashSet<>();
        for (String w : normalized.split("[^a-z0-9]+")) {
            if (w.length() >= 2 && !STOP_WORDS.contains(w)) words.add(w);
        }
        return new ArrayList<>(words);
    }

    static SqlQuery buildSql(JobSearchRequest r, String tsQuery){
        StringBuilder sql = new StringBuilder("""
                SELECT id, title, company, location, remote, seniority,
                       salary_min, salary_max, posted_at,
                       ts_rank_cd(search_vec, q) AS score
                FROM jobs, to_tsquery('english', ?) AS q
                WHERE active = true AND search_vec @@ q
                """);
        List<Object> params = new ArrayList<>();
        params.add(tsQuery);

        if (r.isRemote() != null) {
            sql.append(" AND remote = ?\n");
            params.add(r.isRemote());
        }
        if (r.getLocation() != null && !r.getLocation().isBlank()) {
            sql.append(" AND lower(location) = lower(?)\n");
            params.add(r.getLocation().trim());
        }
        if (r.getSeniority() != null && !r.getSeniority().isBlank()) {
            sql.append(" AND lower(seniority) = lower(?)\n");
            params.add(r.getSeniority().trim());
        }

        sql.append(" ORDER BY score DESC, id\n LIMIT ? OFFSET ?");
        params.add(r.getSize());
        params.add(r.getPage() * r.getSize());
        return new SqlQuery(sql.toString(), params);
    }
    public List<SearchHit> search(JobSearchRequest request) {
        List<SearchHit> strict = run(request, toAndTsQuery(request.getQueryText()));
        if (strict.size() >= request.getSize()) {
            return strict;
        }
        return fill(strict, run(request, toTsQuery(request.getQueryText())), request.getSize());
    }

    private List<SearchHit> run(JobSearchRequest request, String tsQuery) {
        if (tsQuery.isEmpty()) return List.of();
        SqlQuery query = buildSql(request, tsQuery);
        return jdbcTemplate.query(query.sql(), new SearchHitRowMapper(), query.params().toArray());
    }
    static List<SearchHit> fill(List<SearchHit> first, List<SearchHit> second, int size) {
        Set<Long> seen = new HashSet<>();
        List<SearchHit> out = new ArrayList<>();
        for (SearchHit h : first) {
            if (seen.add(h.job().getId())) out.add(h);
        }
        for (SearchHit h : second) {
            if (out.size() >= size) break;
            if (seen.add(h.job().getId())) out.add(h);
        }
        return out;
    }
    static String toAndTsQuery(String text) {       // AND: every word
        return String.join(" & ", tokens(text));
    }
    public List<SearchHit> searchOr(JobSearchRequest request) {
        return run(request, toTsQuery(request.getQueryText()));
    }
}
