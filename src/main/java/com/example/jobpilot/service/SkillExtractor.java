package com.example.jobpilot.service;

import java.util.*;

public class SkillExtractor {
    private final Map<String,String> aliasToCanonical=new HashMap<>();
    private final int maxTokens;
    public SkillExtractor(List<String> lines){
        int longest=1;
        for(String raw:lines){
            String line=raw.strip();
            if(line.isEmpty() || line.startsWith("#")){
                continue;
            }
            String[]names=line.split("\\|");
            String canonical=names[0].strip();
            for(String name:names){
                String key=String.join(" ",tokens(name));
                if(key.isEmpty()) continue;
                String existing=aliasToCanonical.putIfAbsent(key,canonical);
                if(existing!=null && !existing.equals(canonical)){
                    throw new IllegalArgumentException("Alias '"+ name.strip() + "' belongs to both "+ existing + " and " + canonical);
                }
                longest=Math.max(longest,key.split(" ").length);
            }
        }
        this.maxTokens=longest;
    }
    static List<String> tokens(String text){
        if(text==null) return List.of();
        String t=text.toLowerCase(Locale.ROOT)
                .replace("c++","cpp").replace("c#","csharp")
                .replace(".net","dotnet").replace("f#","fsharp");
        List<String> out=new ArrayList<>();
        for(String w:t.split("[^a-z0-9]+")){
            if(!w.isEmpty()){
                out.add(w);
            }
        }
        return out;
    }
    public List<String> extract(String text){
        List<String> tokens=tokens(text);
        Set<String> found=new LinkedHashSet<>();
        int i=0;
        while(i<tokens.size()){
            int matched=0;
            for(int n=Math.min(maxTokens,tokens.size()-i); n>=1; n--){
                String canonical=aliasToCanonical.get(String.join(" ",tokens.subList(i,i+n)));
                if(canonical!=null){
                    found.add(canonical);
                    matched=n;
                    break;
                }
            }
            i+=Math.max(matched,1);
        }
        return List.copyOf(found);
    }
}
