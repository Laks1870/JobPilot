package com.example.jobpilot.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

@Entity
@Table(name="jobs")
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotBlank
    @Column(nullable = false)
    private String company;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String location;

    private boolean remote;

    private String seniority;

    @Column(columnDefinition = "TEXT")
    private String skills;

    private Long salaryMin;
    private Long salaryMax;

    @Column(nullable = false)
    private Instant postedAt= Instant.now();

    private boolean active=true;

    @Column(unique = true)
    private Long externalId;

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
    public Instant getPostedAt() {
        return postedAt;
    }
    public void setPostedAt(Instant postedAt) {
        this.postedAt = postedAt;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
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
    public Long getExternalId() {
        return externalId;
    }
    public void setExternalId(Long externalId) {
        this.externalId = externalId;
    }
}
