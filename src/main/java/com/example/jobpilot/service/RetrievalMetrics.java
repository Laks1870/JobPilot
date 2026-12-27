package com.example.jobpilot.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class RetrievalMetrics {
    private RetrievalMetrics() {}

    private static boolean isRelevant(Map<Long,Integer> grades, Long id){
        return grades.getOrDefault(id,0) >= 1;
    }
    public static double recallAtK(List<Long> ranked, Map<Long,Integer>grades,int k){
        long totalRelevant=grades.values().stream().filter(g -> g>=1).count();
        if(totalRelevant==0){
            return 0;
        }
        long found=ranked.stream().limit(k).filter(id -> isRelevant(grades, id)).count();
        return (double) found/totalRelevant;
    }
    public static double precisionAtK(List<Long> ranked, Map<Long,Integer>grades,int k){
        long found=ranked.stream().limit(k).filter(id -> isRelevant(grades, id)).count();
        return (double) found/k;
    }
    public static double reciprocalRank(List<Long> ranked, Map<Long,Integer>grades){
        for(int i=0; i<ranked.size(); i++){
            if(isRelevant(grades, ranked.get(i))){
                return 1.0/(i+1);
            }
        }
        return 0;
    }
    public static double ndcgAtK(List<Long>ranked,Map<Long,Integer> grades,int k){
        List<Integer> actual=new ArrayList<>();
        for(Long id:ranked.stream().limit(k).toList()){
            actual.add(grades.getOrDefault(id,0));
        }
        List<Integer> ideal=grades.values().stream()
                .sorted(Comparator.reverseOrder())
                .limit(k)
                .toList();
        double idealDcg=dcg(ideal);
        return idealDcg==0?0:dcg(actual)/idealDcg;
    }
    private static double dcg(List<Integer> grades) {
        double sum = 0;
        for (int i = 0; i < grades.size(); i++) {
            double gain = Math.pow(2, grades.get(i)) - 1;          // grade 2 is worth 3x grade 1
            double discount = Math.log(i + 2) / Math.log(2);       // log2(rank + 1)
            sum += gain / discount;
        }
        return sum;
    }
}
