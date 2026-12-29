package com.example.jobpilot.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class JobSkillService {
    private static final int BATCH=500;
    private final JdbcTemplate jdbcTemplate;
    private final SkillExtractor extractor;
    public JobSkillService(JdbcTemplate jdbcTemplate, SkillExtractor extractor) {
        this.jdbcTemplate = jdbcTemplate;
        this.extractor = extractor;
    }
    public int backfill(){
        long lastId=0;
        int updated=0;
        while(true){
            List<Map<String,Object>> rows=jdbcTemplate.queryForList(
                    "SELECT id, title, description FROM jobs \"\n" +
                            "                            + \"WHERE id > ? AND (skills IS NULL OR skills = '') ORDER BY id LIMIT ?",lastId,BATCH
            );
            if(rows.isEmpty()) break;
            List<Object[]> args=new ArrayList<>();
            for (Map<String, Object> row : rows) {
                long id = ((Number) row.get("id")).longValue();
                lastId = id;
                String text = Objects.toString(row.get("title"), "") + " "
                        + Objects.toString(row.get("description"), "");
                List<String> skills = extractor.extract(text);
                if (!skills.isEmpty()) {
                    args.add(new Object[]{String.join(", ", skills), id});
                }
            }
            jdbcTemplate.batchUpdate("UPDATE jobs SET skills = ? WHERE id = ?", args);
            updated += args.size();
        }
        return updated;
    }
}
