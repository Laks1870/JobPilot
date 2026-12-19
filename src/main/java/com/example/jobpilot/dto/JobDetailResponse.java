package com.example.jobpilot.dto;

import jakarta.persistence.Id;

import java.time.Instant;

public class JobDetailResponse {

    private Long id;

    private String title;

    private String company;

    private String location;

    private boolean remote;

    private String seniority;

    private Long salaryMin;

    private Long salaryMax;

    private Instant postedAt;

    private String description;

    private String skills;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getCompany() {
        return company;
    }
    public void setCompany(String company) {
        this.company = company;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public boolean isRemote() {
        return remote;
    }
    public void setRemote(boolean remote) {
        this.remote = remote;
    }
    public String getSeniority() {
        return seniority;
    }
    public void setSeniority(String seniority) {
        this.seniority = seniority;
    }
    public Long getSalaryMin() {
        return salaryMin;
    }
    public void setSalaryMin(Long salaryMin) {
        this.salaryMin = salaryMin;
    }
    public Long getSalaryMax() {
        return salaryMax;
    }
    public void setSalaryMax(Long salaryMax) {
        this.salaryMax = salaryMax;
    }
    public Instant getPostedAt() {
        return postedAt;
    }
    public void setPostedAt(Instant postedAt) {
        this.postedAt = postedAt;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getSkills() {
        return skills;
    }
    public void setSkills(String skills) {
        this.skills = skills;
    }
}
