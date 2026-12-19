package com.example.jobpilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class JobRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String company;

    private String description;

    private String location;

    private boolean remote=false;

    private String seniority;

    private String skills;

    @PositiveOrZero
    private Long salaryMin;

    @PositiveOrZero
    private Long salaryMax;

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
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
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
    public String getSkills() {
        return skills;
    }
    public void setSkills(String skills) {
        this.skills = skills;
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
}
