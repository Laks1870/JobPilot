package com.example.jobpilot.service;

import com.example.jobpilot.dto.SearchHit;
import com.example.jobpilot.entities.Job;
import com.example.jobpilot.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmbeddingService {
    public record EmbedResult(int embedded, int failed, double jobsPerSecond) {}
    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    private static final int DIMENSIONS = 768;
    private static final int MAX_DESCRIPTION_CHARS = 2000;
    private static final int BATCH_SIZE = 32;
    private  int batchSize = 0;

    private EmbeddingModel embeddingModel;
    private JdbcTemplate jdbcTemplate;
    private JobRepository jobRepository;
    public EmbeddingService(JdbcTemplate jdbcTemplate, JobRepository jobRepository, EmbeddingModel embeddingModel) {
        this.jdbcTemplate = jdbcTemplate;
        this.jobRepository = jobRepository;
        this.embeddingModel = embeddingModel;
        this.batchSize=batchSize;
    }
    public static String buildJobText(Job job){
        StringBuilder sb=new StringBuilder();
        appendLine(sb, "Title", job.getTitle());
        appendLine(sb, "Company", job.getCompany());
        appendLine(sb, "Location", job.getLocation());
        appendLine(sb, "Seniority", job.getSeniority());
        appendLine(sb, "Skills", job.getSkills());

        String desc=job.getDescription();
        if(desc!=null && desc.length()>MAX_DESCRIPTION_CHARS){
            desc=desc.substring(0, MAX_DESCRIPTION_CHARS);
        }
        appendLine(sb,"Description",desc);
        return sb.toString().trim();
    }
    private static void appendLine(StringBuilder sb, String label, String value){
        if(value!=null && !value.isBlank()){
            sb.append(label).append(": ").append(value.trim()).append("\n");
        }
    }
    public static String toVectorLiteral(float[] v){
        StringBuilder sb=new StringBuilder("[");
        for(int i=0; i<v.length;i++){
            if(i>0){
                sb.append(',');
            }
            sb.append(v[i]);
        }
        return sb.append("]").toString();
    }
    public float[] embedText(String text){
        float[] vector=embeddingModel.embed(text);
        if(vector.length!=DIMENSIONS){
            throw new IllegalStateException("Expected "+ DIMENSIONS +" dimensions but model returned "+vector.length);
        }
        return vector;
    }
    public void embedJob(Job job){
        float[] vector =embedText(buildJobText(job));
        jdbcTemplate.update(
                "UPDATE jobs SET embedding = ?::vector WHERE id = ?",
                toVectorLiteral(vector),job.getId()
        );
    }
    public EmbedResult embedAll(){
        List<Long> ids=jdbcTemplate.queryForList("SELECT id FROM jobs WHERE embedding IS NULL AND active = true", Long.class);
        int embedded=0;
        int failed=0;
        long start=System.nanoTime();

        for(int i=0; i<ids.size();i+=BATCH_SIZE){
            List<Long>chunk=ids.subList(i,Math.min(i+BATCH_SIZE, ids.size()));
            List<Job> jobs = jobRepository.findAllById(chunk);
            try {
                embedded += embedBatch(jobs);
            } catch (RuntimeException e) {
                log.warn("Batch failed, retrying one by one: {}", e.getMessage());
                for (Job job : jobs) {
                    try { embedJob(job); embedded++; }
                    catch (RuntimeException ex) { failed++; log.warn("Job {} failed: {}", job.getId(), ex.getMessage()); }
                }
            }
        }
        double seconds =(System.nanoTime()-start)/1_000_000_000.0;
        double rate=seconds>0 ? embedded/seconds:0;
        log.info("Embedded {} jobs, {} failed, {} jobs/sec", embedded, failed, String.format("%.2f", rate));
        return new EmbedResult(embedded,failed,rate);
    }
    public int  embedBatch(List<Job> jobs){
        if(jobs.isEmpty()){
            return 0;
        }
        List<String>texts=jobs.stream().map(EmbeddingService::buildJobText).toList();
        List<float[]>vectors=embeddingModel.embed(texts);
        if(vectors.size()!=jobs.size()) {
            throw new IllegalStateException("Sent " + jobs.size() + "texts but got" + vectors.size() + "vectors");
        }
        List<Object[]> args=new ArrayList<>();
        for(int i=0; i<jobs.size(); i++){
            float[]v=vectors.get(i);
            if(v.length!=DIMENSIONS){
                throw new IllegalStateException("Expected " + DIMENSIONS + " dimensions but got " + v.length);
            }
            args.add(new Object[]{toVectorLiteral(v),jobs.get(i).getId()});
        }
        jdbcTemplate.batchUpdate("UPDATE jobs SET embedding = ?::vector WHERE id = ?", args);
        return jobs.size();
    }
}
