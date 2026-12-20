package com.example.jobpilot.dto;

import java.util.List;

public class MatchResponse {
    private Long id;

    private int Score;

    private List<String> matchedSkills;

    private List<String> missingSkills;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public int getScore() {
        return Score;
    }
    public void setScore(int score) {
        Score = score;
    }
    public List<String> getMatchedSkills() {
        return matchedSkills;
    }
    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }
    public List<String> getMissingSkills() {
        return missingSkills;
    }
    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }
}
