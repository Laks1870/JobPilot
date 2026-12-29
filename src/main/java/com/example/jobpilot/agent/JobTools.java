package com.example.jobpilot.agent;

import com.example.jobpilot.dto.JobDetailResponse;
import com.example.jobpilot.dto.JobSearchRequest;
import com.example.jobpilot.dto.MatchResponse;
import com.example.jobpilot.dto.SearchHit;
import com.example.jobpilot.exception.JobNotFoundException;
import com.example.jobpilot.exception.ResumeNotFoundException;
import com.example.jobpilot.service.JobSearchService;
import com.example.jobpilot.service.JobService;
import com.example.jobpilot.service.MatchService;
import com.example.jobpilot.tools.ToolBudget;
import org.springframework.ai.tool.annotation.Tool;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class JobTools {
    static final String LIMIT_MESSAGE="TOOL_LIMIT_REACHED: no more tool calls are allowed. Answer the user now with what you have.";
    static final int MAX_RESULTS=5;
    static final int MAX_DESCRIPTIONS_CHARS=1500;

    private final Long candidateId;
    private final ToolBudget budget;
    private final JobSearchService searchService;
    private final JobService jobService;
    private final MatchService matchService;
    private final Set<Long> proposedSaves=new LinkedHashSet<>();

    public JobTools(Long candidateId, ToolBudget budget, JobSearchService searchService, JobService jobService, MatchService matchService) {
        this.candidateId = candidateId;
        this.budget = budget;
        this.searchService = searchService;
        this.jobService = jobService;
        this.matchService = matchService;
    }

    @Tool(description = "Search job postings. Input: a short natural-language query such as "
            + "'python data scientist'. Returns up to 5 jobs, one per line, each starting with its id.")
    public String searchJobs(String query){
        if(!budget.tryUse()) return LIMIT_MESSAGE;
        JobSearchRequest request=new JobSearchRequest();
        request.setQueryText(query);
        request.setPage(0);
        request.setSize(MAX_RESULTS);

        List<SearchHit> hits=searchService.search(request);
        if (hits.isEmpty()) return "No jobs found for that query.";
        StringBuilder sb = new StringBuilder();
        for (SearchHit hit : hits) {
            var job = hit.job();
            sb.append("id=").append(job.getId())
                    .append(" | ").append(clean(job.getTitle(), 80))
                    .append(" | ").append(clean(job.getCompany(), 60))
                    .append(" | ").append(clean(job.getLocation(), 60))
                    .append(" | ").append(clean(job.getSeniority(), 30))
                    .append('\n');
        }
        return sb.toString();
    }
    @Tool(description = "Get the details of one job by its numeric id. Input: the job id from a search result.")
    public String getJobDetails(Long jobId){
        if(!budget.tryUse()) return LIMIT_MESSAGE;
        try{
            JobDetailResponse d=jobService.getById(jobId);
            return "Title: " + clean(d.getTitle(), 80) + "\n"
                    + "Company: " + clean(d.getCompany(), 60) + "\n"
                    + "Skills: " + clean(d.getSkills(), 200) + "\n"
                    + "<job_data>" + clean(d.getDescription(), MAX_DESCRIPTIONS_CHARS) + "</job_data>";
        } catch (JobNotFoundException e){
            return "There is no job with id " + jobId + ".";
        }
    }
    @Tool(description =  "Compare the user's resume with one job. Input: the job id. "
            + "Returns a match score from 0 to 100 plus matched and missing skills.")
    public String matchResume(Long  jobId){
        if(!budget.tryUse()) return LIMIT_MESSAGE;
        try{
            MatchResponse m= matchService.match(candidateId, jobId);
            return "Match score: " + m.getScore() + "/100. Matched skills: " + m.getMatchedSkills()
                    + ". Missing skills: " + m.getMissingSkills() + ".";
        } catch (ResumeNotFoundException e){
            return "The user has not uploaded a resume yet, so matching is not possible.";
        } catch (JobNotFoundException e){
            return "There is no job with id " + jobId + ".";
        }
    }
    @Tool(description = "Propose saving a job for the user. Input: the job id. "
            + "This does not save anything by itself: the user has to confirm.")
    public String saveJob(Long jobId){
        if(!budget.tryUse()) return LIMIT_MESSAGE;
        try {
            jobService.getById(jobId);                  // make sure the job exists
        } catch (JobNotFoundException e) {
            return "There is no job with id " + jobId + ".";
        }
        proposedSaves.add(jobId);
        return "Proposed saving job " + jobId + ". The user must confirm it in the app.";
    }
    public Set<Long> proposedSaves() {
        return Set.copyOf(proposedSaves);
    }

    // Untrusted text: remove angle brackets (so it cannot fake our <job_data> tags), flatten whitespace, truncate.
    static String clean(String text, int max) {
        if (text == null) return "";
        String s = text.replace('<', ' ').replace('>', ' ').replaceAll("\\s+", " ").trim();
        return s.length() > max ? s.substring(0, max) : s;
    }
}
