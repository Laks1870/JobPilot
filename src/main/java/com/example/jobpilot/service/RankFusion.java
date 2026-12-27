package com.example.jobpilot.service;

import com.example.jobpilot.dto.JobSummaryResponse;
import com.example.jobpilot.dto.SearchHit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RankFusion {
    private RankFusion() {}


    public static List<SearchHit> fuse(List<List<SearchHit>> rankings, int k, int topN) {
        List<Double> equal = rankings.stream().map(r -> 1.0).toList();
        return fuse(rankings, equal, k, topN);
    }

    public static List<SearchHit> fuse(List<List<SearchHit>> rankings, List<Double> weights, int k, int topN) {
        Map<Long, Double> scores = new HashMap<>();
        Map<Long, JobSummaryResponse> jobs = new HashMap<>();

        for (int i = 0; i < rankings.size(); i++) {
            double weight = weights.get(i);
            int rank = 1;
            for (SearchHit hit : rankings.get(i)) {
                Long id = hit.job().getId();
                scores.merge(id, weight / (k + rank), Double::sum);
                jobs.putIfAbsent(id, hit.job());
                rank++;
            }
        }

        return scores.entrySet().stream()
                .sorted((a, b) -> {
                    int byScore = Double.compare(b.getValue(), a.getValue());
                    return byScore != 0 ? byScore : Long.compare(a.getKey(), b.getKey());
                })
                .limit(topN)
                .map(e -> new SearchHit(jobs.get(e.getKey()), e.getValue()))
                .toList();
    }
}
