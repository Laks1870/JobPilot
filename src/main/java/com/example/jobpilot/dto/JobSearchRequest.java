package com.example.jobpilot.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class JobSearchRequest {

    @NotBlank
    private String queryText;

    private Boolean remote;

    private String location;

    private String seniority;

    @Min(0)
    private int page=0;

    @Min(1) @Max(100)
    private int size=20;

    public String getQueryText() {
        return queryText;
    }
    public void setQueryText(String queryText) {
        this.queryText = queryText;
    }
    public Boolean isRemote() {
        return remote;
    }
    public void setRemote(Boolean remote) {
        this.remote = remote;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public String getSeniority() {
        return seniority;
    }
    public void setSeniority(String seniority) {
        this.seniority = seniority;
    }
    public int getPage() {
        return page;
    }
    public void setPage(int page) {
        this.page = page;
    }
    public int getSize() {
        return size;
    }
    public void setSize(int size) {
        this.size = size;
    }
}
