package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.SearchHit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;


@Service
public class EvalRunner {
    static final int K=10;
    static final int MIN_RELEVANT=3;
    public record MethodResult(String method, int queries,double recall, double precision,
                               double mrr, double ndcg,double unjudged,double p50Ms, double p95Ms,Map<String, Double> ndcgByQuery){}
    private final JobSearchService vectorSearch;
    private final KeywordSearchService keywordSearch;
    private final HybridSearchService hybridSearch;
    private final JdbcTemplate jdbcTemplate;

    public EvalRunner(JobSearchService vectorSearch, KeywordSearchService keywordSearch,
                      HybridSearchService hybridSearch, JdbcTemplate jdbcTemplate) {
        this.vectorSearch = vectorSearch;
        this.keywordSearch = keywordSearch;
        this.hybridSearch = hybridSearch;
        this.jdbcTemplate = jdbcTemplate;
    }
    static Map<String, Map<Long,Integer>> parseGrades(List<String> lines){
        Map<String, Map<Long,Integer>> result = new LinkedHashMap<>();
        for(int i=1; i<lines.size(); i++){
            if(lines.get(i).isBlank()) continue;
            String []c=lines.get(i).split("\t",-1);
            if(c.length<8){
                throw new IllegalArgumentException("Line "+(i+1)+": expected 8 columns");
            }
            String grade=c[7].trim();
            if(!grade.matches("[012]")){
                throw new IllegalArgumentException("Line " + (i + 1) + ": grade must be 0, 1 or 2 but was '" + grade + "'");
            }
            String query=c[0].replaceAll("^\"|\"$", "").trim();
            result.computeIfAbsent(query,q->new HashMap<>())
                    .put(Long.parseLong(c[1].trim()), Integer.parseInt(grade));
        }
        return result;
    }
    static double mean (List<Double> values){
        return values.isEmpty() ? 0 : values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
    static double percentile(List<Double> values,double p){
        if(values.isEmpty()) return 0;
        List<Double> sorted=new ArrayList<>(values);
        Collections.sort(sorted);
        int index=(int)Math.ceil(p/100.0 *sorted.size())-1;
        return sorted.get(Math.max(0,Math.min(index,sorted.size()-1)));
    }
    static final Set<String> HELD_OUT = Set.of(
            "high paying sales jobs with commission", "remote entry level marketing jobs",
            "accountant", "machine learning engineer", "PMP project manager", "SAP consultant");

    static boolean inSplit(String query, String split) {
        return switch (split) {
            case "all" -> true;
            case "heldout" -> HELD_OUT.contains(query);
            case "tuning" -> !HELD_OUT.contains(query);
            default -> throw new IllegalArgumentException("split must be all, tuning or heldout");
        };
    }

   static String toMarkdown(List<MethodResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("| method | queries | recall@10 | precision@10 | MRR | nDCG@10 | unjudged@10 | p50 ms | p95 ms |\n");
        sb.append("|---|---|---|---|---|---|---|---|---|\n");
        for (MethodResult r : results) {
            sb.append(String.format(java.util.Locale.ROOT,
                    "| %s | %d | %.3f | %.3f | %.3f | %.3f | %.2f | %.0f | %.0f |\n",
                    r.method(), r.queries(), r.recall(), r.precision(), r.mrr(), r.ndcg(),
                    r.unjudged(), r.p50Ms(), r.p95Ms()));
        }
        return sb.toString();
    }

    public String run(Path gradedFile, String split) throws IOException {
        Map<String, Map<Long, Integer>> grades = parseGrades(Files.readAllLines(gradedFile));
        Map<Long, Long> externalIds = loadExternalIds();

        Map<String, Function<JobSearchRequest, List<SearchHit>>> methods = new LinkedHashMap<>();
        methods.put("keyword or-only", keywordSearch::searchOr);
        methods.put("keyword and-first", keywordSearch::search);
        methods.put("hybrid w=1 k=60", r -> hybridSearch.search(r, 1.0, 60));
        methods.put("hybrid w=2 k=60", r -> hybridSearch.search(r, 2.0, 60));
        methods.put("hybrid w=3 k=60", r -> hybridSearch.search(r, 3.0, 60));
        methods.put("hybrid w=2 k=20", r -> hybridSearch.search(r, 2.0, 20));

        List<MethodResult> results = new ArrayList<>();
        for (var method : methods.entrySet()) {
            method.getValue().apply(request(grades.keySet().iterator().next()));   // warm-up

            Map<String, Double> byQuery = new LinkedHashMap<>();
            List<Double> recall = new ArrayList<>(), precision = new ArrayList<>(), latency = new ArrayList<>(),
                    ndcg = new ArrayList<>(), rr = new ArrayList<>(), unjudged = new ArrayList<>();

            for (var q : grades.entrySet()) {
                Map<Long, Integer> g = q.getValue();
                if (!inSplit(q.getKey(), split) || !eligible(g)) continue;

                long start = System.nanoTime();
                List<SearchHit> hits = method.getValue().apply(request(q.getKey()));
                latency.add((System.nanoTime() - start) / 1_000_000.0);

                List<Long> ranked = hits.stream().map(h -> externalIds.get(h.job().getId())).toList();
                recall.add(RetrievalMetrics.recallAtK(ranked, g, K));
                precision.add(RetrievalMetrics.precisionAtK(ranked, g, K));
                rr.add(RetrievalMetrics.reciprocalRank(ranked, g));
                double nd = RetrievalMetrics.ndcgAtK(ranked, g, K);
                ndcg.add(nd);
                byQuery.put(q.getKey(), nd);
                unjudged.add((double) ranked.stream().filter(id -> !g.containsKey(id)).count());
            }

            results.add(new MethodResult(method.getKey(), recall.size(), mean(recall), mean(precision),
                    mean(rr), mean(ndcg), mean(unjudged),
                    percentile(latency, 50), percentile(latency, 95), byQuery));
        }
        return toMarkdown(results) + "\n" + perQueryMarkdown(results);
    }
    static String perQueryMarkdown(List<MethodResult> results) {
        StringBuilder sb = new StringBuilder("| query |");
        for (MethodResult r : results) sb.append(' ').append(r.method()).append(" nDCG |");
        sb.append('\n').append("|---|").append("---|".repeat(results.size())).append('\n');
        for (String query : results.get(0).ndcgByQuery().keySet()) {
            sb.append("| ").append(query).append(" |");
            for (MethodResult r : results) {
                sb.append(String.format(java.util.Locale.ROOT, " %.3f |", r.ndcgByQuery().get(query)));
            }
            sb.append('\n');
        }
        return sb.toString();
    }
    private JobSearchRequest request(String query){
        JobSearchRequest r=new JobSearchRequest();
        r.setQueryText(query);
        r.setPage(0);
        r.setSize(K);
        return r;
    }
    private Map<Long, Long> loadExternalIds() {
        Map<Long, Long> map = new HashMap<>();
        jdbcTemplate.query("SELECT id, external_id FROM jobs WHERE external_id IS NOT NULL",
                rs -> { map.put(rs.getLong("id"), rs.getLong("external_id")); });
        return map;
    }
    static boolean eligible(Map<Long, Integer> grades) {
        return grades.values().stream().filter(g -> g >= 1).count() >= MIN_RELEVANT;
    }
}
